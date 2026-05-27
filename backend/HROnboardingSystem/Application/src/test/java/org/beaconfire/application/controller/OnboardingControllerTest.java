package org.beaconfire.application.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.beaconfire.application.document.Employee;
import org.beaconfire.application.dto.ApplicationWorkFlowResult;
import org.beaconfire.application.exception.ApplicationNotFoundException;
import org.beaconfire.application.exception.ApplicationNotFoundExceptionHandler;
import org.beaconfire.application.service.OnboardingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OnboardingController.class)
@Import(ApplicationNotFoundExceptionHandler.class)
class OnboardingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OnboardingService onboardingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void submitTest() throws Exception {
        when(onboardingService.submitOnboarding(any(Employee.class))).thenReturn("EMP-001");

        Employee employee = new Employee();
        employee.setFirstName("John");
        employee.setLastName("Doe");
        employee.setEmail("john@example.com");

        // POST /api/application/submit
        mockMvc.perform(post("/api/application/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isOk())
                // $.message-> json message
                .andExpect(jsonPath("$.message").value("Onboarding form submitted successfully"))
                .andExpect(jsonPath("$.data.EmployeeID").value("EMP-001"));
    }

    @Test
    void getStatusTest() throws Exception {
        ApplicationWorkFlowResult result = new ApplicationWorkFlowResult(
                "EMP-001", "Pending", "Onboarding", null,
                LocalDateTime.of(2025, 1, 1, 10, 0),
                LocalDateTime.of(2025, 1, 2, 10, 0)
        );
        when(onboardingService.getApplicationStatus("EMP-001")).thenReturn(result);

        // GET /api/application/status/{employeeId}
        mockMvc.perform(get("/api/application/status/EMP-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Status checked successfully"))
                .andExpect(jsonPath("$.data.ApplicationWorkFlow.employeeID").value("EMP-001"))
                .andExpect(jsonPath("$.data.ApplicationWorkFlow.status").value("Pending"));
    }

    @Test
    void getEmployeeTest() throws Exception {
        Employee employee = new Employee();
        employee.setFirstName("Jane");
        employee.setLastName("Smith");
        when(onboardingService.getEmployee("EMP-002")).thenReturn(employee);

        // GET /api/application/{employeeId}
        mockMvc.perform(get("/api/application/EMP-002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Employee retrieved successfully"))
                .andExpect(jsonPath("$.data.Employee.firstName").value("Jane"))
                .andExpect(jsonPath("$.data.Employee.lastName").value("Smith"));
    }

    @Test
    void reviseTest() throws Exception {
        doNothing().when(onboardingService).reviseOnboarding(eq("EMP-003"), any(Employee.class));

        Employee patch = new Employee();
        patch.setFirstName("Updated");

        // PATCH /api/application/{employeeId}/revise
        mockMvc.perform(patch("/api/application/EMP-003/revise")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Revise Onboarding form successfully"));
    }

}
