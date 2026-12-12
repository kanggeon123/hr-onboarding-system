package com.beaconfire.hiring.controller;

import com.beaconfire.hiring.dto.*;
import com.beaconfire.hiring.enums.ApplicationStatus;
import com.beaconfire.hiring.enums.ApplicationType;
import com.beaconfire.hiring.exception.GlobalExceptionHandler;
import com.beaconfire.hiring.exception.ResourceNotFoundException;
import com.beaconfire.hiring.service.ApplicationReviewService;
import com.beaconfire.hiring.service.RegistrationTokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HRHiringController.class)
@Import(GlobalExceptionHandler.class)
class HRHiringControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RegistrationTokenService tokenService;

    @MockBean
    private ApplicationReviewService reviewService;

    @Autowired
    private ObjectMapper objectMapper;

    // -----------------------------------------------------------------------
    // POST /api/hr/hiring/registration-token
    // -----------------------------------------------------------------------

    @Test
    void generateRegistrationToken_success() throws Exception {
        GenerateTokenResponse response = new GenerateTokenResponse(
                "new.hire@example.com",
                "token-abc",
                "http://localhost:5173/register?token=token-abc",
                LocalDateTime.of(2026, 5, 27, 3, 0));
        when(tokenService.generateTokenAndSendEmail("new.hire@example.com", 1))
                .thenReturn(response);

        mockMvc.perform(post("/api/hr/hiring/registration-token")
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new.hire@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new.hire@example.com"))
                .andExpect(jsonPath("$.token").value("token-abc"))
                .andExpect(jsonPath("$.registrationLink")
                        .value("http://localhost:5173/register?token=token-abc"));

        verify(tokenService).generateTokenAndSendEmail("new.hire@example.com", 1);
    }

    @Test
    void generateRegistrationToken_blankEmail_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/hr/hiring/registration-token")
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void generateRegistrationToken_invalidEmailFormat_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/hr/hiring/registration-token")
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    // -----------------------------------------------------------------------
    // GET /api/hr/hiring/applications
    // -----------------------------------------------------------------------

    @Test
    void getOngoingApplications_returnsListOfSummaries() throws Exception {
        ApplicationSummaryResponse s1 = new ApplicationSummaryResponse(
                "1", "Amy Chen", "amy@example.com",
                ApplicationType.ONBOARDING, ApplicationStatus.PENDING,
                LocalDateTime.of(2026, 5, 24, 10, 0));
        ApplicationSummaryResponse s2 = new ApplicationSummaryResponse(
                "2", "Brian Patel", "brian@example.com",
                ApplicationType.STEM_OPT, ApplicationStatus.PENDING,
                LocalDateTime.of(2026, 5, 25, 10, 0));
        when(reviewService.getOngoingApplications()).thenReturn(List.of(s1, s2));

        mockMvc.perform(get("/api/hr/hiring/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].legalFullName").value("Amy Chen"))
                .andExpect(jsonPath("$[0].status").value("PENDING"))
                .andExpect(jsonPath("$[1].id").value("2"))
                .andExpect(jsonPath("$[1].applicationType").value("STEM_OPT"));
    }

    @Test
    void getOngoingApplications_empty_returnsEmptyArray() throws Exception {
        when(reviewService.getOngoingApplications()).thenReturn(List.of());

        mockMvc.perform(get("/api/hr/hiring/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // -----------------------------------------------------------------------
    // GET /api/hr/hiring/applications/{id}
    // -----------------------------------------------------------------------

    @Test
    void getApplication_success() throws Exception {
        ApplicationDetailResponse detail = buildDetailResponse("1");
        when(reviewService.getApplication("1")).thenReturn(detail);

        mockMvc.perform(get("/api/hr/hiring/applications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.firstName").value("Charles"))
                .andExpect(jsonPath("$.lastName").value("Liu"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void getApplication_notFound_returns404() throws Exception {
        when(reviewService.getApplication("999"))
                .thenThrow(new ResourceNotFoundException("ApplicationWorkFlow", "999"));

        mockMvc.perform(get("/api/hr/hiring/applications/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // -----------------------------------------------------------------------
    // PATCH /api/hr/hiring/applications/{id}/comment
    // -----------------------------------------------------------------------

    @Test
    void addApplicationComment_success() throws Exception {
        ApplicationDetailResponse detail = buildDetailResponse("1");
        when(reviewService.addApplicationComment("1", "Please fix address"))
                .thenReturn(detail);

        mockMvc.perform(patch("/api/hr/hiring/applications/1/comment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"Please fix address\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"));

        verify(reviewService).addApplicationComment("1", "Please fix address");
    }

    @Test
    void addApplicationComment_blankComment_returnsBadRequest() throws Exception {
        mockMvc.perform(patch("/api/hr/hiring/applications/1/comment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void addApplicationComment_notFound_returns404() throws Exception {
        when(reviewService.addApplicationComment("999", "Some comment"))
                .thenThrow(new ResourceNotFoundException("ApplicationWorkFlow", "999"));

        mockMvc.perform(patch("/api/hr/hiring/applications/999/comment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"Some comment\"}"))
                .andExpect(status().isNotFound());
    }

    // -----------------------------------------------------------------------
    // PATCH /api/hr/hiring/applications/{applicationId}/documents/{documentId}/comment
    // -----------------------------------------------------------------------

    @Test
    void addDocumentComment_success() throws Exception {
        ApplicationDetailResponse detail = buildDetailResponse("1");
        when(reviewService.addDocumentComment("1", "doc-1", "Wrong file"))
                .thenReturn(detail);

        mockMvc.perform(patch("/api/hr/hiring/applications/1/documents/doc-1/comment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"Wrong file\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"));

        verify(reviewService).addDocumentComment("1", "doc-1", "Wrong file");
    }

    @Test
    void addDocumentComment_notFound_returns404() throws Exception {
        when(reviewService.addDocumentComment("1", "doc-999", "Wrong file"))
                .thenThrow(new ResourceNotFoundException("Document not found: doc-999"));

        mockMvc.perform(patch("/api/hr/hiring/applications/1/documents/doc-999/comment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"Wrong file\"}"))
                .andExpect(status().isNotFound());
    }

    // -----------------------------------------------------------------------
    // POST /api/hr/hiring/applications/{id}/approve
    // -----------------------------------------------------------------------

    @Test
    void approve_success() throws Exception {
        DecisionResponse resp = new DecisionResponse(
                "1", ApplicationStatus.APPROVED, "Application approved successfully.");
        when(reviewService.approve("1")).thenReturn(resp);

        mockMvc.perform(post("/api/hr/hiring/applications/1/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationId").value("1"))
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.message").value("Application approved successfully."));
    }

    @Test
    void approve_alreadyApproved_returnsConflict() throws Exception {
        when(reviewService.approve("2"))
                .thenThrow(new IllegalStateException(
                        "Application 2 is not PENDING (current status: APPROVED)"));

        mockMvc.perform(post("/api/hr/hiring/applications/2/approve"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void approve_notFound_returns404() throws Exception {
        when(reviewService.approve("999"))
                .thenThrow(new ResourceNotFoundException("ApplicationWorkFlow", "999"));

        mockMvc.perform(post("/api/hr/hiring/applications/999/approve"))
                .andExpect(status().isNotFound());
    }

    // -----------------------------------------------------------------------
    // POST /api/hr/hiring/applications/{id}/reject
    // -----------------------------------------------------------------------

    @Test
    void reject_success() throws Exception {
        DecisionResponse resp = new DecisionResponse(
                "1", ApplicationStatus.REJECTED,
                "Application rejected. Reason: Missing documents.");
        when(reviewService.reject("1", "Missing documents.")).thenReturn(resp);

        mockMvc.perform(post("/api/hr/hiring/applications/1/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"Missing documents.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationId").value("1"))
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.message", containsString("Missing documents.")));
    }

    @Test
    void reject_blankComment_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/hr/hiring/applications/1/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void reject_notFound_returns404() throws Exception {
        when(reviewService.reject(eq("999"), anyString()))
                .thenThrow(new ResourceNotFoundException("ApplicationWorkFlow", "999"));

        mockMvc.perform(post("/api/hr/hiring/applications/999/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"Missing file\"}"))
                .andExpect(status().isNotFound());
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private ApplicationDetailResponse buildDetailResponse(String id) {
        return new ApplicationDetailResponse(
                id,
                null,
                "Charles Liu",
                "Charles",
                "Liu",
                null,
                null,
                "charles@example.com",
                "3237818787",
                null,
                "6789",
                LocalDate.of(1996, 2, 1),
                "Male",
                "H1-B",
                null,
                null,
                "1 Main St, San Jose, CA",
                ApplicationStatus.PENDING,
                ApplicationType.ONBOARDING,
                null,
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of());
    }
}
