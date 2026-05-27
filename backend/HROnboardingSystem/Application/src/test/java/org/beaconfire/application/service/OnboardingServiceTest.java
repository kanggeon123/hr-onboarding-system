package org.beaconfire.application.service;

import org.beaconfire.application.document.Employee;
import org.beaconfire.application.dto.ApiResponse;
import org.beaconfire.application.dto.ApplicationWorkFlowResult;
import org.beaconfire.application.entity.ApplicationStatus;
import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.beaconfire.application.exception.ApplicationNotFoundException;
import org.beaconfire.application.feign.EmployeeClient;
import org.beaconfire.application.repository.OnboardingApplicationWorkFlowRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OnboardingServiceTest {

    @Mock private EmployeeClient employeeClient;
    @Mock private RestTemplate restTemplate;
    @Mock private OnboardingApplicationWorkFlowRepository workFlowRepository;

    @InjectMocks
    private OnboardingService onboardingService;

    // -----------------------------------------------------------------------
    // submitOnboarding
    // -----------------------------------------------------------------------

    @Test
    void submitOnboardingTest() {
        // given
        Employee employee = new Employee();
        employee.setFirstName("John");
        employee.setLastName("Doe");

        Map<String, String> data = new HashMap<>();
        data.put("employeeId", "EMP123");
        ApiResponse<Map<String, String>> response = new ApiResponse<>("created", data);

        when(employeeClient.createEmployee(any(Employee.class))).thenReturn(response);

        // when
        String result = onboardingService.submitOnboarding(employee);

        // then: returned employeeId is correct
        assertEquals("EMP123", result);
        verify(employeeClient, times(1)).createEmployee(employee);

        // then: workflow is saved with correct fields
        ArgumentCaptor<ApplicationWorkFlow> captor = ArgumentCaptor.forClass(ApplicationWorkFlow.class);
        verify(workFlowRepository, times(1)).save(captor.capture());

        ApplicationWorkFlow saved = captor.getValue();
        assertEquals("EMP123",                         saved.getEmployeeId());
        assertEquals(ApplicationStatus.PENDING.name(), saved.getStatus());
        assertEquals("Onboarding",                     saved.getApplicationType());
    }

    // -----------------------------------------------------------------------
    // getApplicationStatus
    // -----------------------------------------------------------------------

    @Test
    void applicationStatusTest() {
        // given
        LocalDateTime createTime = LocalDateTime.of(2025, 1, 1, 10, 0);
        LocalDateTime modifyTime = LocalDateTime.of(2025, 1, 2, 10, 0);
        ApplicationWorkFlow workflow = buildWorkflow(
                "EMP-001", "Pending", "Onboarding", "All good", createTime, modifyTime);
        when(workFlowRepository.findByEmployeeId("EMP-001")).thenReturn(Optional.of(workflow));

        // when
        ApplicationWorkFlowResult result = onboardingService.getApplicationStatus("EMP-001");

        // then: all six fields of ApplicationWorkFlowResult are mapped from the workflow
        assertThat(result.getEmployeeID()).isEqualTo("EMP-001");
        assertThat(result.getStatus()).isEqualTo("Pending");
        assertThat(result.getApplicationType()).isEqualTo("Onboarding");
        assertThat(result.getComment()).isEqualTo("All good");
        assertThat(result.getCreateDate()).isEqualTo(createTime);
        assertThat(result.getLastModificationDate()).isEqualTo(modifyTime);
    }

    @Test
    void applicationStatus_notFound_throwsException() {
        // given: no workflow found for the given id
        when(workFlowRepository.findByEmployeeId("EMP-999")).thenReturn(Optional.empty());

        // when + then
        assertThatThrownBy(() -> onboardingService.getApplicationStatus("EMP-999"))
                .isInstanceOf(ApplicationNotFoundException.class);
    }

    // -----------------------------------------------------------------------
    // getEmployee
    // -----------------------------------------------------------------------

    @Test
    void employeeTest() {
        // given
        Employee employee = new Employee();
        employee.setFirstName("Jane");

        Map<String, Employee> dataMap = new HashMap<>();
        dataMap.put("Employee", employee);
        ApiResponse<Map<String, Employee>> feignResponse = new ApiResponse<>("ok", dataMap);

        when(employeeClient.getEmployee("EMP-002")).thenReturn(feignResponse);

        // when
        Employee result = onboardingService.getEmployee("EMP-002");

        // then
        assertThat(result.getFirstName()).isEqualTo("Jane");
        verify(employeeClient, times(1)).getEmployee("EMP-002");
    }

    // -----------------------------------------------------------------------
    // reviseOnboarding
    // -----------------------------------------------------------------------

    @Test
    void reviseOnboardingTest() {
        // given
        Employee patch = new Employee();
        patch.setFirstName("Updated");

        ApplicationWorkFlow workflow = buildWorkflow(
                "EMP-003", "Rejected", "Onboarding", "Rejected comment");
        when(workFlowRepository.findByEmployeeId("EMP-003")).thenReturn(Optional.of(workflow));

        ResponseEntity<ApiResponse<Void>> mockResponse =
                ResponseEntity.ok(new ApiResponse<>("ok", null));
        when(restTemplate.exchange(
                anyString(), eq(HttpMethod.PATCH),
                any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(mockResponse);

        when(workFlowRepository.save(any(ApplicationWorkFlow.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // when
        onboardingService.reviseOnboarding("EMP-003", patch);

        // then: PATCH request sent to the correct employee URL
        verify(restTemplate, times(1)).exchange(
                eq("http://Employee/api/employees/EMP-003"),
                eq(HttpMethod.PATCH),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        );

        // then: workflow status is reset to PENDING after revision
        ArgumentCaptor<ApplicationWorkFlow> captor = ArgumentCaptor.forClass(ApplicationWorkFlow.class);
        verify(workFlowRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(ApplicationStatus.PENDING.name());
    }

    @Test
    void reviseOnboarding_notFound_throwsException() {
        // given: restTemplate.exchange is called before repo lookup in the service
        ResponseEntity<ApiResponse<Void>> mockResponse =
                ResponseEntity.ok(new ApiResponse<>("ok", null));
        when(restTemplate.exchange(
                anyString(), eq(HttpMethod.PATCH),
                any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(mockResponse);

        // given: no workflow found for the given id
        when(workFlowRepository.findByEmployeeId("EMP-999")).thenReturn(Optional.empty());

        Employee patch = new Employee();
        patch.setFirstName("Updated");

        // when + then
        assertThatThrownBy(() -> onboardingService.reviseOnboarding("EMP-999", patch))
                .isInstanceOf(ApplicationNotFoundException.class);
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private ApplicationWorkFlow buildWorkflow(String employeeId, String status,
                                              String type, String comment) {
        return buildWorkflow(employeeId, status, type, comment,
                LocalDateTime.now(), LocalDateTime.now());
    }

    private ApplicationWorkFlow buildWorkflow(String employeeId, String status,
                                              String type, String comment,
                                              LocalDateTime createDate,
                                              LocalDateTime lastModDate) {
        ApplicationWorkFlow w = new ApplicationWorkFlow();
        w.setEmployeeId(employeeId);
        w.setStatus(status);
        w.setApplicationType(type);
        w.setComment(comment);
        w.setCreateDate(createDate);
        w.setLastModificationDate(lastModDate);
        return w;
    }
}
