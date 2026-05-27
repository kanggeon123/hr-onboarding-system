package org.beaconfire.application.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.beaconfire.application.dto.ApiResponse;
import org.beaconfire.application.dto.ApplicationTrackingDto;
import org.beaconfire.application.dto.VisaStatusDto;
import org.beaconfire.application.entity.ApplicationStatus;
import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.beaconfire.application.service.ApplicationWorkFlowService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VisaStatusController.class)
class VisaStatusControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplicationWorkFlowService applicationWorkFlowService;

    // -----------------------------------------------------------------------
    // GET /api/visa-status/employee/{employeeId}
    // -----------------------------------------------------------------------

    @Test
    void getEmployeeLatestVisaStatusTest() throws Exception {
        // given
        ApplicationWorkFlow workflow = buildWorkflow(1, "EMP-001", "OPT", "PENDING_I20");
        when(applicationWorkFlowService.getEmployeeLatestVisaStatus("EMP-001")).thenReturn(workflow);

        // when + then
        mockMvc.perform(get("/api/visa-status/employee/EMP-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.employeeId").value("EMP-001"))
                .andExpect(jsonPath("$.applicationType").value("OPT"))
                .andExpect(jsonPath("$.status").value("PENDING_I20"));
    }

    // -----------------------------------------------------------------------
    // GET /api/visa-status/all
    // -----------------------------------------------------------------------

    @Test
    void getAllVisaStatusesTest() throws Exception {
        // given
        VisaStatusDto dto1 = VisaStatusDto.builder()
                .employeeId("EMP-001").name("John Doe")
                .workAuthorization("OPT").applicationStatus("PENDING_I20").applicationId(1)
                .build();
        VisaStatusDto dto2 = VisaStatusDto.builder()
                .employeeId("EMP-002").name("Jane Smith")
                .workAuthorization("OPT").applicationStatus("PENDING_RECEIPT").applicationId(2)
                .build();
        when(applicationWorkFlowService.getAllVisaStatuses()).thenReturn(Arrays.asList(dto1, dto2));

        // when + then
        mockMvc.perform(get("/api/visa-status/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].employeeId").value("EMP-001"))
                .andExpect(jsonPath("$[0].name").value("John Doe"))
                .andExpect(jsonPath("$[0].applicationStatus").value("PENDING_I20"))
                .andExpect(jsonPath("$[1].employeeId").value("EMP-002"))
                .andExpect(jsonPath("$[1].applicationStatus").value("PENDING_RECEIPT"));
    }

    // -----------------------------------------------------------------------
    // GET /api/visa-status/tracking
    // -----------------------------------------------------------------------

    @Test
    void getApplicationTrackingTest() throws Exception {
        // given
        ApplicationTrackingDto dto = ApplicationTrackingDto.builder()
                .id(1).name("John Doe")
                .applicationType("OPT").status("PENDING_I20")
                .lastModificationDate(LocalDateTime.of(2026, 1, 15, 10, 0))
                .build();
        when(applicationWorkFlowService.getApplicationTracking()).thenReturn(Arrays.asList(dto));

        // when + then
        mockMvc.perform(get("/api/visa-status/tracking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("John Doe"))
                .andExpect(jsonPath("$[0].applicationType").value("OPT"))
                .andExpect(jsonPath("$[0].status").value("PENDING_I20"));
    }

    // -----------------------------------------------------------------------
    // POST /api/visa-status
    // -----------------------------------------------------------------------

    @Test
    void createApplicationTest() throws Exception {
        // given
        ApplicationWorkFlow saved = buildWorkflow(10, "EMP-001", "OPT", "PENDING_I20");
        when(applicationWorkFlowService.createApplication("EMP-001", "OPT", ApplicationStatus.PENDING_I20))
                .thenReturn(saved);

        // when + then
        mockMvc.perform(post("/api/visa-status")
                        .param("employeeId", "EMP-001")
                        .param("applicationType", "OPT")
                        .param("status", "PENDING_I20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.employeeId").value("EMP-001"))
                .andExpect(jsonPath("$.applicationType").value("OPT"))
                .andExpect(jsonPath("$.status").value("PENDING_I20"));
    }

    // -----------------------------------------------------------------------
    // PATCH /api/visa-status/{id}
    // -----------------------------------------------------------------------

    @Test
    void updateApplicationTest() throws Exception {
        // given
        ApplicationWorkFlow updated = buildWorkflow(5, "EMP-001", "OPT", "APPROVED");
        updated.setComment("Approved by HR");
        when(applicationWorkFlowService.updateApplication(5, ApplicationStatus.APPROVED, "Approved by HR"))
                .thenReturn(updated);

        // when + then
        mockMvc.perform(patch("/api/visa-status/5")
                        .param("status", "APPROVED")
                        .param("comment", "Approved by HR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.comment").value("Approved by HR"));
    }

    // -----------------------------------------------------------------------
    // POST /api/visa-status/{id}/employee/{employeeId}/upload/opt
    // -----------------------------------------------------------------------

    @Test
    void uploadOptDocumentTest() throws Exception {
        // given
        ApiResponse<String> response = new ApiResponse<>(
                "Document uploaded and status updated to PENDING_RECEIPT", null);
        when(applicationWorkFlowService.handleOptDocumentUpload(eq(1), eq("EMP-001"), any()))
                .thenReturn(response);

        MockMultipartFile file = new MockMultipartFile(
                "file", "opt-receipt.pdf", "application/pdf", "content".getBytes());

        // when + then
        mockMvc.perform(multipart("/api/visa-status/1/employee/EMP-001/upload/opt")
                        .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Document uploaded and status updated to PENDING_RECEIPT"));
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
