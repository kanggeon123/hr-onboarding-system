package org.beaconfire.application.service;

import org.beaconfire.application.document.Employee;
import org.beaconfire.application.dto.ApiResponse;
import org.beaconfire.application.dto.ApplicationWorkFlowResult;
import org.beaconfire.application.entity.ApplicationStatus;
import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.beaconfire.application.exception.ApplicationNotFoundException;
import org.beaconfire.application.feign.EmployeeClient;
import org.beaconfire.application.repository.ApplicationWorkFlowRepository;
import org.junit.jupiter.api.DisplayName;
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
import java.util.Arrays;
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
    @Mock private ApplicationWorkFlowRepository workFlowRepository;

    @InjectMocks
    private OnboardingService onboardingService;


    @Test
    void submitOnboardingTest() {
        // given
        Employee employee = new Employee();
        employee.setFirstName("John");
        employee.setLastName("Doe");

        Map<String, String> data = new HashMap<>();
        data.put("employeeId", "EMP123");

        ApiResponse<Map<String, String>> response = new ApiResponse<>("created", data);

        // when
        when(employeeClient.createEmployee(any(Employee.class)))
                .thenReturn(response);

        // then
        String result = onboardingService.submitOnboarding(employee);
        assertEquals("EMP123", result);

        verify(employeeClient, times(1))
                .createEmployee(employee);

        // verify workflow saved
        ArgumentCaptor<ApplicationWorkFlow> captor =
                ArgumentCaptor.forClass(ApplicationWorkFlow.class);

        // get argument
        verify(workFlowRepository, times(1))
                .save(captor.capture());

        ApplicationWorkFlow savedWorkflow = captor.getValue();

        assertEquals("EMP123", savedWorkflow.getEmployeeId());
        assertEquals(ApplicationStatus.PENDING, savedWorkflow.getStatus());
        assertEquals("Onboarding", savedWorkflow.getApplicationType());
    }

    @Test
    void applicationStatusTest() {
        // given
        ApplicationWorkFlow workflow = buildWorkflow("EMP-001", "Pending", "Onboarding", null);
        when(workFlowRepository.findByEmployeeID("EMP-001")).thenReturn(Arrays.asList(workflow));

        // when
        ApplicationWorkFlowResult result = onboardingService.getApplicationStatus("EMP-001");

        // then
        assertThat(result.getEmployeeID()).isEqualTo("EMP-001");
        assertThat(result.getStatus()).isEqualTo("PENDING");
        assertThat(result.getStatus()).isEqualTo("Pending");
        assertThat(result.getApplicationType()).isEqualTo("Onboarding");
    }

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
    }

    @Test
    void reviseOnboardingTest() {
        // given
        Employee patch = new Employee();
        patch.setFirstName("Updated");

        ApplicationWorkFlow workflow = buildWorkflow("EMP-003", "Rejected", "Onboarding", "Rejected comment");
        when(workFlowRepository.findByEmployeeID("EMP-003")).thenReturn(Arrays.asList(workflow));

        ResponseEntity<ApiResponse<Void>> mockResponse =
                ResponseEntity.ok(new ApiResponse<>("ok", null));
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.PATCH),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(mockResponse);

        // save = input
        when(workFlowRepository.save(any(ApplicationWorkFlow.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // when
        onboardingService.reviseOnboarding("EMP-003", patch);

        // then
        ArgumentCaptor<ApplicationWorkFlow> captor = ArgumentCaptor.forClass(ApplicationWorkFlow.class);
        verify(workFlowRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(ApplicationStatus.PENDING);
    }


    private ApplicationWorkFlow buildWorkflow(String employeeId, String status,
                                              String type, String comment) {
        ApplicationWorkFlow w = new ApplicationWorkFlow();
        w.setEmployeeId(employeeId);
        w.setStatus(ApplicationStatus.valueOf(status));
        w.setApplicationType(type);
        w.setComment(comment);
        w.setCreateDate(LocalDateTime.now());
        w.setLastModificationDate(LocalDateTime.now());
        return w;
    }
}
