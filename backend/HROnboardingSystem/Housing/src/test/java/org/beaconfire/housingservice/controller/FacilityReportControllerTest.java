package org.beaconfire.housingservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.beaconfire.housingservice.dto.*;
import org.beaconfire.housingservice.exception.GlobalExceptionHandler;
import org.beaconfire.housingservice.service.FacilityReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class FacilityReportControllerTest {

    @Mock private FacilityReportService facilityReportService;

    @InjectMocks private FacilityReportController facilityReportController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(facilityReportController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .setValidator(validator)
                .build();
    }

    // ──────────────────────── 辅助方法 ────────────────────────

    private FacilityReportResponse buildReportResponse() {
        return FacilityReportResponse.builder()
                .reportId(1)
                .facilityId(1)
                .facilityType("Washer")
                .employeeId("emp-001")
                .title("Broken washer")
                .description("The washer is broken")
                .createDate(LocalDateTime.of(2024, 1, 15, 10, 0))
                .status("Open")
                .comments(Collections.emptyList())
                .build();
    }

    // ─────────────────────── GET /houses/{houseId}/reports ───────────────────────

    @Test
    void getReportsByHouseId_returns200_withDefaultPagination() throws Exception {
        PagedResponse<FacilityReportResponse> pagedResponse = PagedResponse.<FacilityReportResponse>builder()
                .content(List.of(buildReportResponse()))
                .pageNumber(0).pageSize(5).totalElements(1).totalPages(1).last(true)
                .build();

        when(facilityReportService.getReportsByHouseId(1, 0, 5)).thenReturn(pagedResponse);

        mockMvc.perform(get("/houses/1/reports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].reportId").value(1))
                .andExpect(jsonPath("$.content[0].status").value("Open"))
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(5))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void getReportsByHouseId_returns200_withCustomPaginationParams() throws Exception {
        PagedResponse<FacilityReportResponse> pagedResponse = PagedResponse.<FacilityReportResponse>builder()
                .content(Collections.emptyList())
                .pageNumber(1).pageSize(3).totalElements(0).totalPages(0).last(true)
                .build();

        when(facilityReportService.getReportsByHouseId(1, 1, 3)).thenReturn(pagedResponse);

        mockMvc.perform(get("/houses/1/reports").param("page", "1").param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pageNumber").value(1))
                .andExpect(jsonPath("$.pageSize").value(3))
                .andExpect(jsonPath("$.content").isEmpty());
    }

    // ─────────────────────── GET /reports/{reportId} ───────────────────────

    @Test
    void getReportById_returns200_whenReportExists() throws Exception {
        when(facilityReportService.getReportById(1)).thenReturn(buildReportResponse());

        mockMvc.perform(get("/reports/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportId").value(1))
                .andExpect(jsonPath("$.title").value("Broken washer"))
                .andExpect(jsonPath("$.facilityType").value("Washer"))
                .andExpect(jsonPath("$.status").value("Open"))
                .andExpect(jsonPath("$.employeeId").value("emp-001"));
    }

    @Test
    void getReportById_returns400_whenServiceThrowsRuntimeException() throws Exception {
        when(facilityReportService.getReportById(99))
                .thenThrow(new RuntimeException("Facility report not found with id: 99"));

        mockMvc.perform(get("/reports/99"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Facility report not found with id: 99"));
    }

    // ─────────────────────── POST /reports ───────────────────────

    @Test
    void createReport_returns200_whenValidRequest() throws Exception {
        CreateFacilityReportRequest request = CreateFacilityReportRequest.builder()
                .facilityId(1)
                .employeeId("emp-001")
                .title("Broken washer")
                .description("The washer is broken")
                .build();

        when(facilityReportService.createReport(any(CreateFacilityReportRequest.class)))
                .thenReturn(buildReportResponse());

        mockMvc.perform(post("/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportId").value(1))
                .andExpect(jsonPath("$.status").value("Open"))
                .andExpect(jsonPath("$.title").value("Broken washer"));
    }

    @Test
    void createReport_returns400_whenTitleIsBlank() throws Exception {
        CreateFacilityReportRequest request = CreateFacilityReportRequest.builder()
                .facilityId(1)
                .employeeId("emp-001")
                .title("")        // @NotBlank 应拒绝
                .build();

        mockMvc.perform(post("/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createReport_returns400_whenFacilityIdIsNull() throws Exception {
        CreateFacilityReportRequest request = CreateFacilityReportRequest.builder()
                .facilityId(null)   // @NotNull 应拒绝
                .employeeId("emp-001")
                .title("Broken washer")
                .build();

        mockMvc.perform(post("/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createReport_returns400_whenEmployeeIdIsBlank() throws Exception {
        CreateFacilityReportRequest request = CreateFacilityReportRequest.builder()
                .facilityId(1)
                .employeeId("")    // @NotBlank 应拒绝
                .title("Broken washer")
                .build();

        mockMvc.perform(post("/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // ─────────────────────── POST /reports/{reportId}/comments ───────────────────────

    @Test
    void addComment_returns200_whenValidRequest() throws Exception {
        CreateFacilityReportCommentRequest request = CreateFacilityReportCommentRequest.builder()
                .employeeId("emp-001")
                .comment("Will fix tomorrow")
                .build();

        FacilityReportDetailResponse response = FacilityReportDetailResponse.builder()
                .detailId(1)
                .employeeId("emp-001")
                .comment("Will fix tomorrow")
                .commentDate(LocalDateTime.of(2024, 1, 16, 9, 0))
                .build();

        when(facilityReportService.addComment(eq(1), any(CreateFacilityReportCommentRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/reports/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.detailId").value(1))
                .andExpect(jsonPath("$.employeeId").value("emp-001"))
                .andExpect(jsonPath("$.comment").value("Will fix tomorrow"));
    }

    @Test
    void addComment_returns400_whenCommentIsBlank() throws Exception {
        CreateFacilityReportCommentRequest request = CreateFacilityReportCommentRequest.builder()
                .employeeId("emp-001")
                .comment("")      // @NotBlank 应拒绝
                .build();

        mockMvc.perform(post("/reports/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addComment_returns400_whenEmployeeIdIsBlank() throws Exception {
        CreateFacilityReportCommentRequest request = CreateFacilityReportCommentRequest.builder()
                .employeeId("")   // @NotBlank 应拒绝
                .comment("test comment")
                .build();

        mockMvc.perform(post("/reports/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // ─────────────────────── PUT /comments/{commentId} ───────────────────────

    @Test
    void updateComment_returns200_whenValidRequest() throws Exception {
        UpdateFacilityReportCommentRequest request = UpdateFacilityReportCommentRequest.builder()
                .employeeId("emp-001")
                .comment("Updated comment text")
                .build();

        FacilityReportDetailResponse response = FacilityReportDetailResponse.builder()
                .detailId(1)
                .employeeId("emp-001")
                .comment("Updated comment text")
                .commentDate(LocalDateTime.of(2024, 1, 17, 10, 0))
                .build();

        when(facilityReportService.updateComment(eq(1), any(UpdateFacilityReportCommentRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/comments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.detailId").value(1))
                .andExpect(jsonPath("$.comment").value("Updated comment text"));
    }

    @Test
    void updateComment_returns400_whenCommentIsBlank() throws Exception {
        UpdateFacilityReportCommentRequest request = UpdateFacilityReportCommentRequest.builder()
                .employeeId("emp-001")
                .comment("")    // @NotBlank 应拒绝
                .build();

        mockMvc.perform(put("/comments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateComment_returns400_whenServiceThrowsRuntimeException() throws Exception {
        UpdateFacilityReportCommentRequest request = UpdateFacilityReportCommentRequest.builder()
                .employeeId("emp-999")
                .comment("Attempting to update others comment")
                .build();

        when(facilityReportService.updateComment(eq(1), any()))
                .thenThrow(new RuntimeException("You can only update your own comment"));

        mockMvc.perform(put("/comments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("You can only update your own comment"));
    }

    // ─────────────────────── PUT /reports/{reportId}/status ───────────────────────

    @Test
    void updateReportStatus_returns200_whenStatusIsClosed() throws Exception {
        UpdateFacilityReportStatusRequest request =
                UpdateFacilityReportStatusRequest.builder().status("Closed").build();

        FacilityReportResponse response = buildReportResponse();
        response.setStatus("Closed");

        when(facilityReportService.updateReportStatus(eq(1), any(UpdateFacilityReportStatusRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/reports/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportId").value(1))
                .andExpect(jsonPath("$.status").value("Closed"));
    }

    @Test
    void updateReportStatus_returns200_whenStatusIsInProgress() throws Exception {
        UpdateFacilityReportStatusRequest request =
                UpdateFacilityReportStatusRequest.builder().status("In Progress").build();

        FacilityReportResponse response = buildReportResponse();
        response.setStatus("In Progress");

        when(facilityReportService.updateReportStatus(eq(1), any(UpdateFacilityReportStatusRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/reports/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("In Progress"));
    }

    @Test
    void updateReportStatus_returns400_whenStatusIsBlank() throws Exception {
        UpdateFacilityReportStatusRequest request =
                UpdateFacilityReportStatusRequest.builder().status("").build();  // @NotBlank 应拒绝

        mockMvc.perform(put("/reports/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateReportStatus_returns400_whenStatusIsInvalid() throws Exception {
        UpdateFacilityReportStatusRequest request =
                UpdateFacilityReportStatusRequest.builder().status("Unknown").build();

        when(facilityReportService.updateReportStatus(eq(1), any()))
                .thenThrow(new RuntimeException("Status must be Open, In Progress, or Closed"));

        mockMvc.perform(put("/reports/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Status must be Open, In Progress, or Closed"));
    }
}
