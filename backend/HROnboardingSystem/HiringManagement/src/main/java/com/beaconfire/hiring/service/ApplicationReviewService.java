package com.beaconfire.hiring.service;

import com.beaconfire.hiring.config.HiringProperties;
import com.beaconfire.hiring.document.Employee;
import com.beaconfire.hiring.document.PersonalDocumentDoc;
import com.beaconfire.hiring.dto.ApplicationDetailResponse;
import com.beaconfire.hiring.dto.ApplicationSummaryResponse;
import com.beaconfire.hiring.dto.DecisionResponse;
import com.beaconfire.hiring.entity.ApplicationWorkFlow;
import com.beaconfire.hiring.enums.ApplicationStatus;
import com.beaconfire.hiring.exception.ResourceNotFoundException;
import com.beaconfire.hiring.repository.ApplicationWorkFlowRepository;
import com.beaconfire.hiring.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for HR's onboarding-application review workflow:
 * <ul>
 *   <li>List all PENDING applications</li>
 *   <li>View full application detail (form + documents)</li>
 *   <li>Add HR comments to the entire application or to individual documents</li>
 *   <li>Approve or reject an application (with email notification)</li>
 * </ul>
 */
@Slf4j
@Service
public class ApplicationReviewService {

    private static final String STATUS_PENDING  = ApplicationStatus.PENDING.name();
    private static final String STATUS_APPROVED = ApplicationStatus.APPROVED.name();
    private static final String STATUS_REJECTED = ApplicationStatus.REJECTED.name();

    private final ApplicationWorkFlowRepository workFlowRepo;
    private final EmployeeRepository            employeeRepo;
    private final ApplicationMapper             mapper;
    private final EmailService                  emailService;
    private final HiringProperties              properties;

    public ApplicationReviewService(ApplicationWorkFlowRepository workFlowRepo,
                                    EmployeeRepository employeeRepo,
                                    ApplicationMapper mapper,
                                    EmailService emailService,
                                    HiringProperties properties) {
        this.workFlowRepo = workFlowRepo;
        this.employeeRepo = employeeRepo;
        this.mapper       = mapper;
        this.emailService = emailService;
        this.properties   = properties;
    }

    // -----------------------------------------------------------------------
    // List – HR landing page: all PENDING applications
    // -----------------------------------------------------------------------

    /**
     * Returns a summary list of every PENDING onboarding application.
     * This is the data shown on the HR landing page.
     */
    public List<ApplicationSummaryResponse> getOngoingApplications() {
        return workFlowRepo.findByStatus(STATUS_PENDING).stream()
                .map(app -> {
                    Employee emp = findEmployee(app.getEmployeeID());
                    return mapper.toSummary(app, emp);
                })
                .collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // Detail – single application view
    // -----------------------------------------------------------------------

    /**
     * Returns the full onboarding application detail for HR review.
     * All fields are read-only from the employee's perspective.
     */
    public ApplicationDetailResponse getApplication(String id) {
        ApplicationWorkFlow app = findWorkFlow(id);
        Employee emp = findEmployee(app.getEmployeeID());
        return mapper.toDetail(app, emp);
    }

    // -----------------------------------------------------------------------
    // Comments
    // -----------------------------------------------------------------------

    /**
     * HR adds or replaces a comment on the entire application.
     * The comment is stored on the ApplicationWorkFlow record in MySQL.
     */
    @Transactional
    public ApplicationDetailResponse addApplicationComment(String id, String comment) {
        ApplicationWorkFlow app = findWorkFlow(id);
        app.setComment(comment);
        workFlowRepo.save(app);

        Employee emp = findEmployee(app.getEmployeeID());
        return mapper.toDetail(app, emp);
    }

    /**
     * HR adds or replaces a comment on a specific uploaded document.
     * The comment is stored in {@code PersonalDocumentDoc.Comment} inside the
     * Employee document in MongoDB.
     *
     * @param applicationId  ApplicationWorkFlow ID
     * @param documentId     PersonalDocumentDoc.ID (MongoDB sub-document ID)
     * @param comment        HR comment text
     */
    @Transactional
    public ApplicationDetailResponse addDocumentComment(String applicationId,
                                                        String documentId,
                                                        String comment) {
        ApplicationWorkFlow app = findWorkFlow(applicationId);
        Employee emp = findEmployee(app.getEmployeeID());

        // Find the target document and update its comment
        PersonalDocumentDoc targetDoc = Optional_getOrThrow(emp, documentId);
        targetDoc.setComment(comment);
        employeeRepo.save(emp);

        return mapper.toDetail(app, emp);
    }

    // -----------------------------------------------------------------------
    // Approve / Reject
    // -----------------------------------------------------------------------

    /**
     * Approves a PENDING application and notifies the employee via email.
     */
    @Transactional
    public DecisionResponse approve(String id) {
        ApplicationWorkFlow app = requirePending(id);
        app.setStatus(STATUS_APPROVED);
        workFlowRepo.save(app);

        String email = findEmployee(app.getEmployeeID()).getEmail();
        emailService.sendApprovalEmail(email);
        log.info("Application {} APPROVED; notification sent to {}", id, email);

        return new DecisionResponse(id, ApplicationStatus.APPROVED,
                "Application approved successfully.");
    }

    /**
     * Rejects a PENDING application with a mandatory HR comment and notifies
     * the employee via email.
     */
    @Transactional
    public DecisionResponse reject(String id, String comment) {
        ApplicationWorkFlow app = requirePending(id);
        app.setStatus(STATUS_REJECTED);
        app.setComment(comment);
        workFlowRepo.save(app);

        Employee emp = findEmployee(app.getEmployeeID());
        String revisionUrl = properties.getFrontendBaseUrl()
                + "/application/" + emp.getID() + "/revise";
        emailService.sendRejectionEmail(emp.getEmail(), comment, revisionUrl);
        log.info("Application {} REJECTED; notification sent to {}", id, emp.getEmail());

        return new DecisionResponse(id, ApplicationStatus.REJECTED,
                "Application rejected. Reason: " + comment);
    }

    // -----------------------------------------------------------------------
    // Private helpers
    // -----------------------------------------------------------------------

    private ApplicationWorkFlow findWorkFlow(String id) {
        int workFlowId;
        try {
            workFlowId = Integer.parseInt(id);
        } catch (NumberFormatException e) {
            throw new ResourceNotFoundException("ApplicationWorkFlow", id);
        }
        return workFlowRepo.findById(workFlowId)
                .orElseThrow(() -> new ResourceNotFoundException("ApplicationWorkFlow", id));
    }

    private Employee findEmployee(String employeeID) {
        return employeeRepo.findById(employeeID)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found for ID: " + employeeID));
    }

    /**
     * Ensures the workflow is still PENDING before approving or rejecting.
     * Throws {@link IllegalStateException} if it has already been decided.
     */
    private ApplicationWorkFlow requirePending(String id) {
        ApplicationWorkFlow app = findWorkFlow(id);
        if (!STATUS_PENDING.equals(app.getStatus())) {
            throw new IllegalStateException(
                    "Application " + id + " is not PENDING (current status: " + app.getStatus() + ")");
        }
        return app;
    }

    /**
     * Locates a {@link PersonalDocumentDoc} inside an Employee's document list
     * by its ID, throwing {@link ResourceNotFoundException} if absent.
     */
    private PersonalDocumentDoc Optional_getOrThrow(Employee emp, String documentId) {
        if (emp.getPersonalDocument() == null) {
            throw new ResourceNotFoundException("Document not found: " + documentId);
        }
        return emp.getPersonalDocument().stream()
                .filter(doc -> documentId.equals(doc.getID()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));
    }
}
