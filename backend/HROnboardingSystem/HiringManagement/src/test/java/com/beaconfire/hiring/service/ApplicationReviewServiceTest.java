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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationReviewServiceTest {

    @Mock
    private ApplicationWorkFlowRepository workFlowRepo;

    @Mock
    private EmployeeRepository employeeRepo;

    @Mock
    private EmailRabbitMQService emailRabbitMQService;

    private ApplicationReviewService service;

    @BeforeEach
    void setUp() {
        HiringProperties properties = new HiringProperties();
        service = new ApplicationReviewService(workFlowRepo, employeeRepo, new ApplicationMapper(),
                emailRabbitMQService, properties);
    }


    @Test
    void getOngoingApplications_returnsPendingApplicationsMappedToSummary() {
        ApplicationWorkFlow app1 = workFlow(1, "emp-1", "PENDING", null);
        ApplicationWorkFlow app2 = workFlow(2, "emp-2", "PENDING", null);
        Employee emp1 = employee("emp-1", "Amy", "Chen", "amy@example.com");
        Employee emp2 = employee("emp-2", "Brian", "Patel", "brian@example.com");

        when(workFlowRepo.findByStatus("PENDING")).thenReturn(List.of(app1, app2));
        when(employeeRepo.findById("emp-1")).thenReturn(Optional.of(emp1));
        when(employeeRepo.findById("emp-2")).thenReturn(Optional.of(emp2));

        List<ApplicationSummaryResponse> result = service.getOngoingApplications();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(ApplicationSummaryResponse::id)
                .containsExactlyInAnyOrder("1", "2");
        assertThat(result).extracting(ApplicationSummaryResponse::status)
                .containsOnly(ApplicationStatus.PENDING);
    }

    @Test
    void getApplicationTest() {
        ApplicationWorkFlow app = workFlow(1, "emp-1", "PENDING", null);
        PersonalDocumentDoc doc = personalDocument("doc-1", "Passport", "docs/passport.pdf");
        Employee emp = employee("emp-1", "Charles", "Liu", "charles@example.com");
        emp.setPersonalDocument(new ArrayList<>(List.of(doc)));

        when(workFlowRepo.findById(1)).thenReturn(Optional.of(app));
        when(employeeRepo.findById("emp-1")).thenReturn(Optional.of(emp));

        ApplicationDetailResponse result = service.getApplication("1");

        assertThat(result.id()).isEqualTo("1");
        assertThat(result.firstName()).isEqualTo("Charles");
        assertThat(result.lastName()).isEqualTo("Liu");
        assertThat(result.email()).isEqualTo("charles@example.com");
        assertThat(result.status()).isEqualTo(ApplicationStatus.PENDING);
        assertThat(result.documents()).hasSize(1);
        assertThat(result.documents().get(0).title()).isEqualTo("Passport");
    }

    @Test
    void addApplicationCommentTest() {
        ApplicationWorkFlow app = workFlow(1, "emp-1", "PENDING", null);
        Employee emp = employee("emp-1", "Charles", "Liu", "charles@example.com");

        when(workFlowRepo.findById(1)).thenReturn(Optional.of(app));
        when(workFlowRepo.save(any(ApplicationWorkFlow.class))).thenAnswer(inv -> inv.getArgument(0));
        when(employeeRepo.findById("emp-1")).thenReturn(Optional.of(emp));

        ApplicationDetailResponse result = service.addApplicationComment("1", "Please fix address");

        assertThat(result.hrComment()).isEqualTo("Please fix address");
        assertThat(app.getComment()).isEqualTo("Please fix address");
        verify(workFlowRepo).save(app);
    }

    @Test
    void addDocumentCommentTest() {
        ApplicationWorkFlow app = workFlow(1, "emp-1", "PENDING", null);
        PersonalDocumentDoc doc = personalDocument("doc-1", "I-20", "docs/i20.pdf");
        Employee emp = employee("emp-1", "Charles", "Liu", "charles@example.com");
        emp.setPersonalDocument(new ArrayList<>(List.of(doc)));

        when(workFlowRepo.findById(1)).thenReturn(Optional.of(app));
        when(employeeRepo.findById("emp-1")).thenReturn(Optional.of(emp));
        when(employeeRepo.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        ApplicationDetailResponse result = service.addDocumentComment("1", "doc-1", "Wrong file");

        assertThat(result.documents()).hasSize(1);
        assertThat(result.documents().get(0).hrComment()).isEqualTo("Wrong file");
        verify(employeeRepo).save(emp);
    }

    // -----------------------------------------------------------------------
    // approve
    // -----------------------------------------------------------------------

    @Test
    void approveTest() {
        ApplicationWorkFlow app = workFlow(1, "emp-1", "PENDING", null);
        Employee emp = employee("emp-1", "Charles", "Liu", "charles@example.com");

        when(workFlowRepo.findById(1)).thenReturn(Optional.of(app));
        when(employeeRepo.findById("emp-1")).thenReturn(Optional.of(emp));

        DecisionResponse response = service.approve("1");

        assertThat(response.applicationId()).isEqualTo("1");
        assertThat(response.status()).isEqualTo(ApplicationStatus.APPROVED);
        assertThat(response.message()).containsIgnoringCase("approved");
        assertThat(app.getStatus()).isEqualTo("APPROVED");
        verify(workFlowRepo).save(app);
        verify(emailRabbitMQService).sendApprovalEmail("charles@example.com");
    }

    @Test
    void rejectTest() {
        ApplicationWorkFlow app = workFlow(1, "emp-1", "PENDING", null);
        Employee emp = employee("emp-1", "Charles", "Liu", "charles@example.com");

        when(workFlowRepo.findById(1)).thenReturn(Optional.of(app));
        when(employeeRepo.findById("emp-1")).thenReturn(Optional.of(emp));

        DecisionResponse response = service.reject("1", "Missing driver's license");

        assertThat(response.applicationId()).isEqualTo("1");
        assertThat(response.status()).isEqualTo(ApplicationStatus.REJECTED);
        assertThat(app.getStatus()).isEqualTo("REJECTED");
        assertThat(app.getComment()).isEqualTo("Missing driver's license");
        verify(workFlowRepo).save(app);
        verify(emailRabbitMQService).sendRejectionEmail(
                eq("charles@example.com"),
                eq("Missing driver's license"),
                any(String.class));
    }

    private ApplicationWorkFlow workFlow(int id, String employeeId, String status, String comment) {
        ApplicationWorkFlow app = new ApplicationWorkFlow();
        app.setId(id);
        app.setEmployeeID(employeeId);
        app.setStatus(status);
        app.setComment(comment);
        app.setApplicationType("ONBOARDING");
        return app;
    }

    private Employee employee(String id, String firstName, String lastName, String email) {
        return Employee.builder()
                .id(id)
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .build();
    }

    // -----------------------------------------------------------------------
    // getApplication — error paths
    // -----------------------------------------------------------------------

    @Test
    void getApplication_invalidId_throwsResourceNotFound() {
        assertThatThrownBy(() -> service.getApplication("not-a-number"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getApplication_workflowNotFound_throwsResourceNotFound() {
        when(workFlowRepo.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getApplication("999"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    // -----------------------------------------------------------------------
    // approve — error paths
    // -----------------------------------------------------------------------

    @Test
    void approve_notPending_throwsIllegalState() {
        ApplicationWorkFlow approvedApp = workFlow(5, "emp-1", "APPROVED", null);
        when(workFlowRepo.findById(5)).thenReturn(Optional.of(approvedApp));

        assertThatThrownBy(() -> service.approve("5"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not PENDING");

        verify(workFlowRepo, never()).save(any());
        verify(emailRabbitMQService, never()).sendApprovalEmail(any());
    }

    @Test
    void approve_rejected_throwsIllegalState() {
        ApplicationWorkFlow rejectedApp = workFlow(6, "emp-1", "REJECTED", "Wrong docs");
        when(workFlowRepo.findById(6)).thenReturn(Optional.of(rejectedApp));

        assertThatThrownBy(() -> service.approve("6"))
                .isInstanceOf(IllegalStateException.class);
    }

    // -----------------------------------------------------------------------
    // reject — error paths
    // -----------------------------------------------------------------------

    @Test
    void reject_notPending_throwsIllegalState() {
        ApplicationWorkFlow approvedApp = workFlow(7, "emp-1", "APPROVED", null);
        when(workFlowRepo.findById(7)).thenReturn(Optional.of(approvedApp));

        assertThatThrownBy(() -> service.reject("7", "Some reason"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not PENDING");

        verify(workFlowRepo, never()).save(any());
        verify(emailRabbitMQService, never()).sendRejectionEmail(any(), any(), any());
    }

    // -----------------------------------------------------------------------
    // addDocumentComment — error paths
    // -----------------------------------------------------------------------

    @Test
    void addDocumentComment_documentNotFound_throwsResourceNotFound() {
        ApplicationWorkFlow app = workFlow(1, "emp-1", "PENDING", null);
        PersonalDocumentDoc doc = personalDocument("doc-1", "I-20", "docs/i20.pdf");
        Employee emp = employee("emp-1", "Charles", "Liu", "charles@example.com");
        emp.setPersonalDocument(new ArrayList<>(List.of(doc)));

        when(workFlowRepo.findById(1)).thenReturn(Optional.of(app));
        when(employeeRepo.findById("emp-1")).thenReturn(Optional.of(emp));

        assertThatThrownBy(() -> service.addDocumentComment("1", "nonexistent-doc", "Wrong file"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("nonexistent-doc");
    }

    @Test
    void addDocumentComment_nullDocumentList_throwsResourceNotFound() {
        ApplicationWorkFlow app = workFlow(1, "emp-1", "PENDING", null);
        Employee emp = employee("emp-1", "Charles", "Liu", "charles@example.com");
        // personalDocument list is null by default

        when(workFlowRepo.findById(1)).thenReturn(Optional.of(app));
        when(employeeRepo.findById("emp-1")).thenReturn(Optional.of(emp));

        assertThatThrownBy(() -> service.addDocumentComment("1", "doc-1", "Wrong file"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // -----------------------------------------------------------------------
    // addApplicationComment — error paths
    // -----------------------------------------------------------------------

    @Test
    void addApplicationComment_workflowNotFound_throwsResourceNotFound() {
        when(workFlowRepo.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addApplicationComment("999", "Some comment"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    private PersonalDocumentDoc personalDocument(String id, String title, String path) {
        PersonalDocumentDoc doc = new PersonalDocumentDoc();
        doc.setId(id);
        doc.setTitle(title);
        doc.setPath(path);
        return doc;
    }
}
