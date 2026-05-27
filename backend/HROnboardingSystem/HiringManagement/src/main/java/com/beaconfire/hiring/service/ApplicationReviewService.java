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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ApplicationReviewService {

    private static final String STATUS_PENDING = ApplicationStatus.PENDING.name();
    private static final String STATUS_APPROVED = ApplicationStatus.APPROVED.name();
    private static final String STATUS_REJECTED = ApplicationStatus.REJECTED.name();

    private final ApplicationWorkFlowRepository workFlowRepo;
    private final EmployeeRepository employeeRepo;
    private final ApplicationMapper mapper;
    private final EmailRabbitMQService emailRabbitMQService;
    // private final EmailService emailService;
    private final HiringProperties properties;

    public ApplicationReviewService(ApplicationWorkFlowRepository workFlowRepo,
                                    EmployeeRepository employeeRepo,
                                    ApplicationMapper mapper,
                                    // EmailService emailService,
                                    EmailRabbitMQService emailRabbitMQService,
                                    HiringProperties properties) {
        this.workFlowRepo = workFlowRepo;
        this.employeeRepo = employeeRepo;
        this.mapper = mapper;
        this.emailRabbitMQService = emailRabbitMQService;
        // this.emailService = emailService;
        this.properties = properties;
    }

    public List<ApplicationSummaryResponse> getOngoingApplications() {
        return workFlowRepo.findByStatus(STATUS_PENDING).stream()
                .map(app -> {
                    Employee emp = findEmployee(app.getEmployeeID());
                    return mapper.toSummary(app, emp);
                })
                .collect(Collectors.toList());
    }

    public ApplicationDetailResponse getApplication(String id) {
        ApplicationWorkFlow app = findWorkFlow(id);
        Employee emp = findEmployee(app.getEmployeeID());
        return mapper.toDetail(app, emp);
    }

    // -----------------------------------------------------------------------
    // Comments
    // -----------------------------------------------------------------------

    @Transactional
    public ApplicationDetailResponse addApplicationComment(String id, String comment) {
        ApplicationWorkFlow app = findWorkFlow(id);
        app.setComment(comment);
        workFlowRepo.save(app);

        Employee emp = findEmployee(app.getEmployeeID());
        return mapper.toDetail(app, emp);
    }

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

    @Transactional
    public DecisionResponse approve(String id) {
        ApplicationWorkFlow app = requirePending(id);
        app.setStatus(STATUS_APPROVED);
        workFlowRepo.save(app);

        String email = findEmployee(app.getEmployeeID()).getEmail();
        emailRabbitMQService.sendApprovalEmail(email);
        log.info("Application {} APPROVED; notification sent to {}", id, email);

        return new DecisionResponse(id, ApplicationStatus.APPROVED,
                "Application approved successfully.");
    }

    @Transactional
    public DecisionResponse reject(String id, String comment) {
        ApplicationWorkFlow app = requirePending(id);
        app.setStatus(STATUS_REJECTED);
        app.setComment(comment);
        workFlowRepo.save(app);

        Employee emp = findEmployee(app.getEmployeeID());
        String revisionUrl = properties.getFrontendBaseUrl()
                + "/application/" + emp.getId() + "/revise";
        emailRabbitMQService.sendRejectionEmail(emp.getEmail(), comment, revisionUrl);
        log.info("Application {} REJECTED; notification sent to {}", id, emp.getEmail());

        return new DecisionResponse(id, ApplicationStatus.REJECTED,
                "Application rejected. Reason: " + comment);
    }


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

    private ApplicationWorkFlow requirePending(String id) {
        ApplicationWorkFlow app = findWorkFlow(id);
        if (!STATUS_PENDING.equals(app.getStatus())) {
            throw new IllegalStateException(
                    "Application " + id + " is not PENDING (current status: " + app.getStatus() + ")");
        }
        return app;
    }

    private PersonalDocumentDoc Optional_getOrThrow(Employee emp, String documentId) {
        if (emp.getPersonalDocument() == null) {
            throw new ResourceNotFoundException("Document not found: " + documentId);
        }
        return emp.getPersonalDocument().stream()
                .filter(doc -> documentId.equals(doc.getId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));
    }
}
