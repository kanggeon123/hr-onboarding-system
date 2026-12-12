package org.beaconfire.application.service;

import org.beaconfire.application.document.Employee;
import org.beaconfire.application.document.PersonalDocumentDoc;
import org.beaconfire.application.document.VisaStatusDoc;
import org.beaconfire.application.dto.ApplicationTrackingDto;
import org.beaconfire.application.dto.ApiResponse;
import org.beaconfire.application.dto.VisaStatusDto;
import org.beaconfire.application.entity.ApplicationStatus;
import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.beaconfire.application.feign.EmployeeClient;
import org.beaconfire.application.repository.ApplicationWorkFlowRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationWorkFlowServiceTest {

    @Mock private ApplicationWorkFlowRepository applicationWorkFlowRepository;
    @Mock private EmployeeClient employeeClient;
    @Mock private S3Service s3Service;
    @Mock private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private ApplicationWorkFlowService applicationWorkFlowService;

    @BeforeEach
    void setUp() {
        // @Value("${rabbitmq.queue}") is not processed by @InjectMocks; set it via reflection
        ReflectionTestUtils.setField(applicationWorkFlowService, "emailQueue", "test-email-queue");
    }

    // -----------------------------------------------------------------------
    // getEmployeeLatestVisaStatus
    // -----------------------------------------------------------------------

    @Test
    void getEmployeeLatestVisaStatus_returnsLastRecord() {
        // given: two records; the last one is the latest
        ApplicationWorkFlow w1 = buildWorkflow(1, "EMP-001", "OPT", "PENDING_I20");
        ApplicationWorkFlow w2 = buildWorkflow(2, "EMP-001", "OPT", "PENDING_RECEIPT");
        when(applicationWorkFlowRepository.findByEmployeeId("EMP-001"))
                .thenReturn(Arrays.asList(w1, w2));

        // when
        ApplicationWorkFlow result = applicationWorkFlowService.getEmployeeLatestVisaStatus("EMP-001");

        // then
        assertThat(result.getId()).isEqualTo(2);
        assertThat(result.getStatus()).isEqualTo("PENDING_RECEIPT");
    }

    @Test
    void getEmployeeLatestVisaStatus_noRecords_returnsNull() {
        // given: no records for employee
        when(applicationWorkFlowRepository.findByEmployeeId("EMP-999"))
                .thenReturn(Collections.emptyList());

        // when
        ApplicationWorkFlow result = applicationWorkFlowService.getEmployeeLatestVisaStatus("EMP-999");

        // then: service returns null when no records found
        assertThat(result).isNull();
    }

    // -----------------------------------------------------------------------
    // createApplication
    // -----------------------------------------------------------------------

    @Test
    void createApplication_noExisting_savesAndReturnsWorkflow() {
        // given: no existing applications for this employee
        when(applicationWorkFlowRepository.findByEmployeeId("EMP-001"))
                .thenReturn(Collections.emptyList());

        ApplicationWorkFlow saved = buildWorkflow(1, "EMP-001", "OPT", "PENDING_I20");
        when(applicationWorkFlowRepository.save(any(ApplicationWorkFlow.class))).thenReturn(saved);

        // when
        ApplicationWorkFlow result = applicationWorkFlowService.createApplication(
                "EMP-001", "OPT", ApplicationStatus.PENDING_I20);

        // then
        assertThat(result.getEmployeeId()).isEqualTo("EMP-001");
        assertThat(result.getApplicationType()).isEqualTo("OPT");
        assertThat(result.getStatus()).isEqualTo("PENDING_I20");
        verify(applicationWorkFlowRepository, times(1)).save(any(ApplicationWorkFlow.class));
    }

    @Test
    void createApplication_approvedExisting_allowsCreation() {
        // given: existing OPT application is APPROVED, so a new one can be created
        ApplicationWorkFlow approved = buildWorkflow(1, "EMP-001", "OPT", "APPROVED");
        when(applicationWorkFlowRepository.findByEmployeeId("EMP-001"))
                .thenReturn(Arrays.asList(approved));

        ApplicationWorkFlow saved = buildWorkflow(2, "EMP-001", "OPT", "PENDING_I20");
        when(applicationWorkFlowRepository.save(any())).thenReturn(saved);

        // when + then: no exception
        ApplicationWorkFlow result = applicationWorkFlowService.createApplication(
                "EMP-001", "OPT", ApplicationStatus.PENDING_I20);
        assertThat(result).isNotNull();
    }

    @Test
    void createApplication_activeExists_throwsException() {
        // given: existing OPT application is still PENDING_I20 (not APPROVED)
        ApplicationWorkFlow active = buildWorkflow(1, "EMP-001", "OPT", "PENDING_I20");
        when(applicationWorkFlowRepository.findByEmployeeId("EMP-001"))
                .thenReturn(Arrays.asList(active));

        // when + then: RuntimeException with "active" in message
        assertThatThrownBy(() -> applicationWorkFlowService.createApplication(
                "EMP-001", "OPT", ApplicationStatus.PENDING_I20))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("active");
    }

    // -----------------------------------------------------------------------
    // updateApplication
    // -----------------------------------------------------------------------

    @Test
    void updateApplication_updatesStatusAndComment() {
        // given
        ApplicationWorkFlow workflow = buildWorkflow(5, "EMP-001", "OPT", "PENDING_I20");
        when(applicationWorkFlowRepository.findById(5)).thenReturn(Optional.of(workflow));
        when(applicationWorkFlowRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // when
        ApplicationWorkFlow result = applicationWorkFlowService.updateApplication(
                5, ApplicationStatus.APPROVED, "Approved by HR");

        // then
        assertThat(result.getStatus()).isEqualTo("APPROVED");
        assertThat(result.getComment()).isEqualTo("Approved by HR");
        verify(applicationWorkFlowRepository, times(1)).save(any());
    }

    @Test
    void updateApplication_nullComment_doesNotOverwriteComment() {
        // given: existing comment should be preserved when null is passed
        ApplicationWorkFlow workflow = buildWorkflow(5, "EMP-001", "OPT", "PENDING_I20");
        workflow.setComment("Original comment");
        when(applicationWorkFlowRepository.findById(5)).thenReturn(Optional.of(workflow));
        when(applicationWorkFlowRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // when
        ApplicationWorkFlow result = applicationWorkFlowService.updateApplication(
                5, ApplicationStatus.APPROVED, null);

        // then: comment remains unchanged
        assertThat(result.getStatus()).isEqualTo("APPROVED");
        assertThat(result.getComment()).isEqualTo("Original comment");
    }

    @Test
    void updateApplication_notFound_throwsException() {
        // given: no record with that id
        when(applicationWorkFlowRepository.findById(999)).thenReturn(Optional.empty());

        // when + then
        assertThatThrownBy(() -> applicationWorkFlowService.updateApplication(
                999, ApplicationStatus.APPROVED, null))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("not found");
    }

    // -----------------------------------------------------------------------
    // getApplicationTracking
    // -----------------------------------------------------------------------

    @Test
    void getApplicationTracking_mapsDtoCorrectly() {
        // given: one active (non-terminal) workflow
        ApplicationWorkFlow workflow = buildWorkflow(1, "EMP-001", "OPT", "PENDING_I20");
        LocalDateTime modTime = LocalDateTime.of(2026, 1, 15, 10, 0);
        workflow.setLastModificationDate(modTime);
        when(applicationWorkFlowRepository.findByStatusNotIn(any())).thenReturn(Arrays.asList(workflow));

        Employee emp = new Employee();
        emp.setFirstName("John");
        emp.setLastName("Doe");
        when(employeeClient.getEmployeeByEmployeeId("EMP-001")).thenReturn(emp);

        // when
        List<ApplicationTrackingDto> result = applicationWorkFlowService.getApplicationTracking();

        // then
        assertThat(result).hasSize(1);
        ApplicationTrackingDto dto = result.get(0);
        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getName()).isEqualTo("John Doe");
        assertThat(dto.getApplicationType()).isEqualTo("OPT");
        assertThat(dto.getStatus()).isEqualTo("PENDING_I20");
        assertThat(dto.getLastModificationDate()).isEqualTo(modTime);
    }

    @Test
    void getApplicationTracking_employeeClientFails_nameIsNull() {
        // given: employee service throws, private helper returns null
        ApplicationWorkFlow workflow = buildWorkflow(1, "EMP-001", "OPT", "PENDING_I20");
        when(applicationWorkFlowRepository.findByStatusNotIn(any())).thenReturn(Arrays.asList(workflow));
        when(employeeClient.getEmployeeByEmployeeId("EMP-001"))
                .thenThrow(new RuntimeException("Employee service unavailable"));

        // when
        List<ApplicationTrackingDto> result = applicationWorkFlowService.getApplicationTracking();

        // then: dto is still built, name is null (graceful degradation)
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isNull();
    }

    // -----------------------------------------------------------------------
    // getAllVisaStatuses
    // -----------------------------------------------------------------------

    @Test
    void getAllVisaStatuses_noEmployees_returnsEmptyList() {
        when(employeeClient.getAllEmployees()).thenReturn(new ApiResponse<>("ok", Collections.emptyList()));

        assertThat(applicationWorkFlowService.getAllVisaStatuses()).isEmpty();
    }

    @Test
    void getAllVisaStatuses_nullResponse_returnsEmptyList() {
        when(employeeClient.getAllEmployees()).thenReturn(null);

        assertThat(applicationWorkFlowService.getAllVisaStatuses()).isEmpty();
    }

    @Test
    void getAllVisaStatuses_employeeServiceThrows_returnsEmptyList() {
        // given: Employee service is down -> degrade gracefully instead of a 500
        when(employeeClient.getAllEmployees()).thenThrow(new RuntimeException("Employee service down"));

        assertThat(applicationWorkFlowService.getAllVisaStatuses()).isEmpty();
    }

    @Test
    void getAllVisaStatuses_employeeWithoutWorkflow_hasNoApplication() {
        // given: every employee is listed, even one who never started a STEM OPT application
        Employee emp = new Employee();
        emp.setId("EMP-010");
        emp.setFirstName("Erin");
        emp.setLastName("Park");
        when(employeeClient.getAllEmployees()).thenReturn(new ApiResponse<>("ok", Arrays.asList(emp)));
        when(applicationWorkFlowRepository.findByEmployeeId("EMP-010")).thenReturn(Collections.emptyList());

        List<VisaStatusDto> result = applicationWorkFlowService.getAllVisaStatuses();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Erin Park");
        assertThat(result.get(0).getApplicationId()).isNull();
        assertThat(result.get(0).getApplicationStatus()).isNull();
    }

    @Test
    void getAllVisaStatuses_visaStatusNull_workAuthIsNull() {
        // given: employee found but visaStatus is null → skip visa block
        ApplicationWorkFlow workflow = buildWorkflow(2, "EMP-002", "OPT", "PENDING_RECEIPT");
        when(applicationWorkFlowRepository.findByEmployeeId("EMP-002"))
                .thenReturn(Arrays.asList(workflow));

        Employee emp = new Employee();
        emp.setFirstName("Jane");
        emp.setLastName("Smith");
        emp.setVisaStatus(null);
        emp.setPersonalDocument(null);
        emp.setId("EMP-002");
        when(employeeClient.getAllEmployees()).thenReturn(new ApiResponse<>("ok", Arrays.asList(emp)));

        // when
        List<VisaStatusDto> result = applicationWorkFlowService.getAllVisaStatuses();

        // then: name is built, workAuth and expDate remain null
        assertThat(result).hasSize(1);
        VisaStatusDto dto = result.get(0);
        assertThat(dto.getName()).isEqualTo("Jane Smith");
        assertThat(dto.getWorkAuthorization()).isNull();
        assertThat(dto.getExpirationDate()).isNull();
        assertThat(dto.getDaysLeft()).isNull();
        assertThat(dto.getDocuments()).isNull();
    }

    @Test
    void getAllVisaStatuses_activeVisaWithEndDate_setsExpDateAndDaysLeft() {
        // given: employee has an active visa (activeFlag=true) with a future end date
        ApplicationWorkFlow workflow = buildWorkflow(3, "EMP-003", "OPT", "PENDING_EAD");
        when(applicationWorkFlowRepository.findByEmployeeId("EMP-003"))
                .thenReturn(Arrays.asList(workflow));

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, 2);
        Date futureEndDate = cal.getTime();

        VisaStatusDoc visa = new VisaStatusDoc();
        visa.setVisaType("OPT");
        visa.setActiveFlag(true);
        visa.setEndDate(futureEndDate);

        Employee emp = new Employee();
        emp.setFirstName("Bob");
        emp.setLastName("Lee");
        emp.setVisaStatus(Arrays.asList(visa));
        emp.setPersonalDocument(null);
        emp.setId("EMP-003");
        when(employeeClient.getAllEmployees()).thenReturn(new ApiResponse<>("ok", Arrays.asList(emp)));

        // when
        List<VisaStatusDto> result = applicationWorkFlowService.getAllVisaStatuses();

        // then: active visa is selected; expDate and daysLeft are both set
        assertThat(result).hasSize(1);
        VisaStatusDto dto = result.get(0);
        assertThat(dto.getName()).isEqualTo("Bob Lee");
        assertThat(dto.getWorkAuthorization()).isEqualTo("OPT");
        assertThat(dto.getExpirationDate()).isNotNull();
        assertThat(dto.getDaysLeft()).isPositive();
    }

    @Test
    void getAllVisaStatuses_noActiveVisa_fallsBackToFirstEntry() {
        // given: visa has activeFlag=false → stream filter misses → orElse picks first entry
        //        endDate is null → expDate and daysLeft remain null
        ApplicationWorkFlow workflow = buildWorkflow(4, "EMP-004", "OPT", "PENDING_I20");
        when(applicationWorkFlowRepository.findByEmployeeId("EMP-004"))
                .thenReturn(Arrays.asList(workflow));

        VisaStatusDoc visa = new VisaStatusDoc();
        visa.setVisaType("OPT");
        visa.setActiveFlag(false);
        visa.setEndDate(null);

        Employee emp = new Employee();
        emp.setFirstName("Alice");
        emp.setLastName("Wang");
        emp.setVisaStatus(Arrays.asList(visa));
        emp.setPersonalDocument(null);
        emp.setId("EMP-004");
        when(employeeClient.getAllEmployees()).thenReturn(new ApiResponse<>("ok", Arrays.asList(emp)));

        // when
        List<VisaStatusDto> result = applicationWorkFlowService.getAllVisaStatuses();

        // then: workAuth comes from the first (fallback) entry; no expDate/daysLeft
        assertThat(result).hasSize(1);
        VisaStatusDto dto = result.get(0);
        assertThat(dto.getWorkAuthorization()).isEqualTo("OPT");
        assertThat(dto.getExpirationDate()).isNull();
        assertThat(dto.getDaysLeft()).isNull();
    }

    @Test
    void getAllVisaStatuses_withDocuments_mapsDocumentsCorrectly() {
        // given: employee has a personal document with a non-null createDate
        ApplicationWorkFlow workflow = buildWorkflow(5, "EMP-005", "OPT", "APPROVED");
        when(applicationWorkFlowRepository.findByEmployeeId("EMP-005"))
                .thenReturn(Arrays.asList(workflow));

        PersonalDocumentDoc doc = new PersonalDocumentDoc();
        doc.setPath("/docs/i20.pdf");
        doc.setTitle("I20 Document");
        doc.setComment("Initial I20");
        doc.setCreateDate(new Date());

        Employee emp = new Employee();
        emp.setFirstName("Carol");
        emp.setLastName("Chen");
        emp.setVisaStatus(null);
        emp.setPersonalDocument(Arrays.asList(doc));
        emp.setId("EMP-005");
        when(employeeClient.getAllEmployees()).thenReturn(new ApiResponse<>("ok", Arrays.asList(emp)));

        // when
        List<VisaStatusDto> result = applicationWorkFlowService.getAllVisaStatuses();

        // then: document fields are mapped; createDate is converted to LocalDate
        assertThat(result).hasSize(1);
        VisaStatusDto dto = result.get(0);
        assertThat(dto.getDocuments()).hasSize(1);
        assertThat(dto.getDocuments().get(0).getPath()).isEqualTo("/docs/i20.pdf");
        assertThat(dto.getDocuments().get(0).getTitle()).isEqualTo("I20 Document");
        assertThat(dto.getDocuments().get(0).getComment()).isEqualTo("Initial I20");
        assertThat(dto.getDocuments().get(0).getCreateDate()).isNotNull();
    }

    @Test
    void getAllVisaStatuses_documentWithNullCreateDate_createDateIsNull() {
        // given: personal document has null createDate → ternary returns null
        ApplicationWorkFlow workflow = buildWorkflow(6, "EMP-006", "OPT", "APPROVED");
        when(applicationWorkFlowRepository.findByEmployeeId("EMP-006"))
                .thenReturn(Arrays.asList(workflow));

        PersonalDocumentDoc doc = new PersonalDocumentDoc();
        doc.setPath("/docs/ead.pdf");
        doc.setTitle("EAD Document");
        doc.setCreateDate(null);

        Employee emp = new Employee();
        emp.setFirstName("Dave");
        emp.setLastName("Kim");
        emp.setVisaStatus(null);
        emp.setPersonalDocument(Arrays.asList(doc));
        emp.setId("EMP-006");
        when(employeeClient.getAllEmployees()).thenReturn(new ApiResponse<>("ok", Arrays.asList(emp)));

        // when
        List<VisaStatusDto> result = applicationWorkFlowService.getAllVisaStatuses();

        // then: document is mapped but createDate is null
        assertThat(result).hasSize(1);
        VisaStatusDto dto = result.get(0);
        assertThat(dto.getDocuments()).hasSize(1);
        assertThat(dto.getDocuments().get(0).getCreateDate()).isNull();
    }

    // -----------------------------------------------------------------------
    // handleOptDocumentUpload
    // -----------------------------------------------------------------------

    @Test
    void handleOptDocumentUpload_uploadsFileAndAdvancesStatus() {
        // given: OPT application in PENDING_I20 state
        ApplicationWorkFlow workflow = buildWorkflow(1, "EMP-001", "OPT", "PENDING_I20");
        // findById is called twice: once in handleOptDocumentUpload, once in updateApplication
        when(applicationWorkFlowRepository.findById(1)).thenReturn(Optional.of(workflow));
        when(s3Service.uploadFile(any())).thenReturn("https://s3.example.com/receipt.pdf");
        when(applicationWorkFlowRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Employee emp = new Employee();
        emp.setEmail("john@example.com");
        when(employeeClient.getEmployeeByEmployeeId("EMP-001")).thenReturn(emp);

        MockMultipartFile file = new MockMultipartFile(
                "file", "opt-receipt.pdf", "application/pdf", "content".getBytes());

        // when
        ApiResponse<String> response = applicationWorkFlowService
                .handleOptDocumentUpload(1, "EMP-001", file);

        // then: PENDING_I20 → PENDING_RECEIPT after upload
        assertThat(response.getMessage()).contains("PENDING_RECEIPT");

        // then: file uploaded to S3
        verify(s3Service, times(1)).uploadFile(file);

        // then: document added to employee's profile
        verify(employeeClient, times(1))
                .addDocument(eq("EMP-001"), any(PersonalDocumentDoc.class));

        // then: email notification sent via RabbitMQ
        verify(rabbitTemplate, times(1))
                .convertAndSend(eq("test-email-queue"), anyString());
    }

    @Test
    void handleOptDocumentUpload_wrongType_throwsException() {
        // given: application is STEM_OPT, not OPT
        ApplicationWorkFlow workflow = buildWorkflow(2, "EMP-001", "STEM_OPT", "PENDING_I20");
        when(applicationWorkFlowRepository.findById(2)).thenReturn(Optional.of(workflow));

        MockMultipartFile file = new MockMultipartFile(
                "file", "doc.pdf", "application/pdf", "content".getBytes());

        // when + then
        assertThatThrownBy(() ->
                applicationWorkFlowService.handleOptDocumentUpload(2, "EMP-001", file))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("not of type OPT");
    }

    @Test
    void handleOptDocumentUpload_employeeMismatch_throwsException() {
        // given: application belongs to EMP-001, but upload is for EMP-999
        ApplicationWorkFlow workflow = buildWorkflow(1, "EMP-001", "OPT", "PENDING_I20");
        when(applicationWorkFlowRepository.findById(1)).thenReturn(Optional.of(workflow));

        MockMultipartFile file = new MockMultipartFile(
                "file", "doc.pdf", "application/pdf", "content".getBytes());

        // when + then
        assertThatThrownBy(() ->
                applicationWorkFlowService.handleOptDocumentUpload(1, "EMP-999", file))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("does not belong");
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private ApplicationWorkFlow buildWorkflow(Integer id, String employeeId,
                                              String type, String status) {
        ApplicationWorkFlow w = new ApplicationWorkFlow();
        w.setId(id);
        w.setEmployeeId(employeeId);
        w.setApplicationType(type);
        w.setStatus(status);
        return w;
    }
}
