package org.beaconfire.housingservice.service;

import org.beaconfire.housingservice.dto.*;
import org.beaconfire.housingservice.entity.*;
import org.beaconfire.housingservice.repository.FacilityReportDetailRepository;
import org.beaconfire.housingservice.repository.FacilityReportRepository;
import org.beaconfire.housingservice.repository.FacilityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FacilityReportServiceTest {

    @Mock private FacilityReportRepository facilityReportRepository;
    @Mock private FacilityReportDetailRepository facilityReportDetailRepository;
    @Mock private FacilityRepository facilityRepository;

    @InjectMocks private FacilityReportService facilityReportService;

    private House house;
    private Facility facility;
    private FacilityReport report;
    private FacilityReportDetail detail;

    @BeforeEach
    void setUp() {
        Landlord landlord = Landlord.builder()
                .id(1).firstName("John").lastName("Doe")
                .email("john@example.com").cellPhone("123")
                .build();

        house = House.builder()
                .id(1).landlord(landlord).address("123 Main St").maxOccupant(4)
                .build();

        facility = Facility.builder()
                .id(1).house(house).type("Washer").description("desc").quantity(1)
                .build();

        report = FacilityReport.builder()
                .id(1)
                .facility(facility)
                .employeeId("emp-001")
                .title("Broken washer")
                .description("The washer is broken")
                .createDate(LocalDateTime.of(2024, 1, 15, 10, 0))
                .status("Open")
                .build();

        detail = FacilityReportDetail.builder()
                .id(1)
                .facilityReport(report)
                .employeeId("emp-001")
                .comment("Will fix tomorrow")
                .createDate(LocalDateTime.of(2024, 1, 16, 9, 0))
                .lastModificationDate(LocalDateTime.of(2024, 1, 16, 9, 0))
                .build();
    }

    // ─────────────────────── getReportsByHouseId ───────────────────────

    @Test
    void getReportsByHouseId_returnsPagedResponseWithCorrectMetadata() {
        Page<FacilityReport> page = new PageImpl<>(List.of(report), PageRequest.of(0, 5), 1);

        when(facilityReportRepository.findByFacilityHouseIdOrderByCreateDateDesc(eq(1), any()))
                .thenReturn(page);
        when(facilityReportDetailRepository.findByFacilityReportIdOrderByCreateDateAsc(1))
                .thenReturn(Collections.emptyList());

        PagedResponse<FacilityReportResponse> result =
                facilityReportService.getReportsByHouseId(1, 0, 5);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getPageNumber()).isEqualTo(0);
        assertThat(result.getPageSize()).isEqualTo(5);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.isLast()).isTrue();
    }

    @Test
    void getReportsByHouseId_returnsEmptyPage_whenNoReportsExist() {
        Page<FacilityReport> emptyPage = new PageImpl<>(
                Collections.emptyList(), PageRequest.of(0, 5), 0);

        when(facilityReportRepository.findByFacilityHouseIdOrderByCreateDateDesc(eq(1), any()))
                .thenReturn(emptyPage);

        PagedResponse<FacilityReportResponse> result =
                facilityReportService.getReportsByHouseId(1, 0, 5);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isEqualTo(0);
        assertThat(result.isLast()).isTrue();
    }

    // ─────────────────────── getReportById ───────────────────────

    @Test
    void getReportById_returnsReportResponse_whenReportExists() {
        when(facilityReportRepository.findById(1)).thenReturn(Optional.of(report));
        when(facilityReportDetailRepository.findByFacilityReportIdOrderByCreateDateAsc(1))
                .thenReturn(List.of(detail));

        FacilityReportResponse result = facilityReportService.getReportById(1);

        assertThat(result.getReportId()).isEqualTo(1);
        assertThat(result.getFacilityId()).isEqualTo(1);
        assertThat(result.getFacilityType()).isEqualTo("Washer");
        assertThat(result.getTitle()).isEqualTo("Broken washer");
        assertThat(result.getStatus()).isEqualTo("Open");
        assertThat(result.getEmployeeId()).isEqualTo("emp-001");
        assertThat(result.getComments()).hasSize(1);
        assertThat(result.getComments().get(0).getComment()).isEqualTo("Will fix tomorrow");
    }

    @Test
    void getReportById_throwsRuntimeException_whenReportNotFound() {
        when(facilityReportRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> facilityReportService.getReportById(99))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Facility report not found with id: 99");
    }

    // ─────────────────────── createReport ───────────────────────

    @Test
    void createReport_savesAndReturnsReportResponse_whenFacilityExists() {
        CreateFacilityReportRequest request = CreateFacilityReportRequest.builder()
                .facilityId(1)
                .employeeId("emp-001")
                .title("Broken washer")
                .description("The washer is broken")
                .build();

        when(facilityRepository.findById(1)).thenReturn(Optional.of(facility));
        when(facilityReportRepository.save(any(FacilityReport.class))).thenReturn(report);
        when(facilityReportDetailRepository.findByFacilityReportIdOrderByCreateDateAsc(1))
                .thenReturn(Collections.emptyList());

        FacilityReportResponse result = facilityReportService.createReport(request);

        assertThat(result.getReportId()).isEqualTo(1);
        assertThat(result.getTitle()).isEqualTo("Broken washer");
        assertThat(result.getStatus()).isEqualTo("Open");
        assertThat(result.getComments()).isEmpty();
        verify(facilityReportRepository).save(any(FacilityReport.class));
    }

    @Test
    void createReport_throwsRuntimeException_whenFacilityNotFound() {
        CreateFacilityReportRequest request = CreateFacilityReportRequest.builder()
                .facilityId(99).employeeId("emp-1").title("Test").build();

        when(facilityRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> facilityReportService.createReport(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Facility not found with id: 99");

        verify(facilityReportRepository, never()).save(any());
    }

    // ─────────────────────── addComment ───────────────────────

    @Test
    void addComment_savesDetailAndReturnsResponse_whenReportExists() {
        CreateFacilityReportCommentRequest request = CreateFacilityReportCommentRequest.builder()
                .employeeId("emp-001")
                .comment("Will fix tomorrow")
                .build();

        when(facilityReportRepository.findById(1)).thenReturn(Optional.of(report));
        when(facilityReportDetailRepository.save(any(FacilityReportDetail.class))).thenReturn(detail);

        FacilityReportDetailResponse result = facilityReportService.addComment(1, request);

        assertThat(result.getDetailId()).isEqualTo(1);
        assertThat(result.getComment()).isEqualTo("Will fix tomorrow");
        assertThat(result.getEmployeeId()).isEqualTo("emp-001");
        assertThat(result.getCommentDate()).isEqualTo(detail.getLastModificationDate());
        verify(facilityReportDetailRepository).save(any(FacilityReportDetail.class));
    }

    @Test
    void addComment_throwsRuntimeException_whenReportNotFound() {
        when(facilityReportRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> facilityReportService.addComment(99,
                CreateFacilityReportCommentRequest.builder()
                        .employeeId("emp-1").comment("test").build()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Facility report not found with id: 99");

        verify(facilityReportDetailRepository, never()).save(any());
    }

    @Test
    void addComment_commentDateFallsBackToCreateDate_whenLastModificationDateIsNull() {
        LocalDateTime createDate = LocalDateTime.of(2024, 1, 16, 9, 0);

        // 模拟 @PrePersist 尚未运行时 lastModificationDate 为 null 的边界情况
        FacilityReportDetail detailNoModDate = FacilityReportDetail.builder()
                .id(2).facilityReport(report).employeeId("emp-002")
                .comment("New comment")
                .createDate(createDate)
                .lastModificationDate(null)
                .build();

        when(facilityReportRepository.findById(1)).thenReturn(Optional.of(report));
        when(facilityReportDetailRepository.save(any())).thenReturn(detailNoModDate);

        FacilityReportDetailResponse result = facilityReportService.addComment(1,
                CreateFacilityReportCommentRequest.builder()
                        .employeeId("emp-002").comment("New comment").build());

        // lastModificationDate 为 null 时，应使用 createDate
        assertThat(result.getCommentDate()).isEqualTo(createDate);
    }

    // ─────────────────────── updateComment ───────────────────────

    @Test
    void updateComment_updatesCommentAndReturnsResponse_whenEmployeeIdMatches() {
        UpdateFacilityReportCommentRequest request = UpdateFacilityReportCommentRequest.builder()
                .employeeId("emp-001")
                .comment("Updated comment")
                .build();

        FacilityReportDetail updated = FacilityReportDetail.builder()
                .id(1).facilityReport(report).employeeId("emp-001")
                .comment("Updated comment")
                .createDate(detail.getCreateDate())
                .lastModificationDate(LocalDateTime.of(2024, 1, 17, 10, 0))
                .build();

        when(facilityReportDetailRepository.findById(1)).thenReturn(Optional.of(detail));
        when(facilityReportDetailRepository.save(detail)).thenReturn(updated);

        FacilityReportDetailResponse result = facilityReportService.updateComment(1, request);

        assertThat(result.getComment()).isEqualTo("Updated comment");
        assertThat(result.getCommentDate()).isEqualTo(updated.getLastModificationDate());
        // 验证 comment 字段已被修改
        assertThat(detail.getComment()).isEqualTo("Updated comment");
        verify(facilityReportDetailRepository).save(detail);
    }

    @Test
    void updateComment_throwsRuntimeException_whenCommentNotFound() {
        when(facilityReportDetailRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> facilityReportService.updateComment(99,
                UpdateFacilityReportCommentRequest.builder()
                        .employeeId("emp-1").comment("test").build()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Comment not found with id: 99");
    }

    @Test
    void updateComment_throwsRuntimeException_whenEmployeeIdMismatches() {
        UpdateFacilityReportCommentRequest request = UpdateFacilityReportCommentRequest.builder()
                .employeeId("emp-999")          // detail.employeeId = "emp-001"
                .comment("Trying to hijack comment")
                .build();

        when(facilityReportDetailRepository.findById(1)).thenReturn(Optional.of(detail));

        assertThatThrownBy(() -> facilityReportService.updateComment(1, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("You can only update your own comment");

        verify(facilityReportDetailRepository, never()).save(any());
    }

    // ─────────────────────── updateReportStatus ───────────────────────

    @Test
    void updateReportStatus_updatesStatus_whenStatusIsOpen() {
        UpdateFacilityReportStatusRequest request =
                UpdateFacilityReportStatusRequest.builder().status("Open").build();

        FacilityReport updated = FacilityReport.builder()
                .id(1).facility(facility).employeeId("emp-001")
                .title("Broken washer").status("Open").build();

        when(facilityReportRepository.findById(1)).thenReturn(Optional.of(report));
        when(facilityReportRepository.save(report)).thenReturn(updated);
        when(facilityReportDetailRepository.findByFacilityReportIdOrderByCreateDateAsc(1))
                .thenReturn(Collections.emptyList());

        FacilityReportResponse result = facilityReportService.updateReportStatus(1, request);

        assertThat(result.getStatus()).isEqualTo("Open");
    }

    @Test
    void updateReportStatus_updatesStatus_whenStatusIsInProgress() {
        UpdateFacilityReportStatusRequest request =
                UpdateFacilityReportStatusRequest.builder().status("In Progress").build();

        FacilityReport updated = FacilityReport.builder()
                .id(1).facility(facility).employeeId("emp-001")
                .title("Broken washer").status("In Progress").build();

        when(facilityReportRepository.findById(1)).thenReturn(Optional.of(report));
        when(facilityReportRepository.save(report)).thenReturn(updated);
        when(facilityReportDetailRepository.findByFacilityReportIdOrderByCreateDateAsc(1))
                .thenReturn(Collections.emptyList());

        FacilityReportResponse result = facilityReportService.updateReportStatus(1, request);

        assertThat(result.getStatus()).isEqualTo("In Progress");
    }

    @Test
    void updateReportStatus_updatesStatus_whenStatusIsClosed() {
        UpdateFacilityReportStatusRequest request =
                UpdateFacilityReportStatusRequest.builder().status("Closed").build();

        FacilityReport updated = FacilityReport.builder()
                .id(1).facility(facility).employeeId("emp-001")
                .title("Broken washer").status("Closed").build();

        when(facilityReportRepository.findById(1)).thenReturn(Optional.of(report));
        when(facilityReportRepository.save(report)).thenReturn(updated);
        when(facilityReportDetailRepository.findByFacilityReportIdOrderByCreateDateAsc(1))
                .thenReturn(Collections.emptyList());

        FacilityReportResponse result = facilityReportService.updateReportStatus(1, request);

        assertThat(result.getStatus()).isEqualTo("Closed");
    }

    @Test
    void updateReportStatus_throwsRuntimeException_whenStatusIsInvalid() {
        UpdateFacilityReportStatusRequest request =
                UpdateFacilityReportStatusRequest.builder().status("Invalid Status").build();

        when(facilityReportRepository.findById(1)).thenReturn(Optional.of(report));

        assertThatThrownBy(() -> facilityReportService.updateReportStatus(1, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Status must be Open, In Progress, or Closed");

        verify(facilityReportRepository, never()).save(any());
    }

    @Test
    void updateReportStatus_throwsRuntimeException_whenReportNotFound() {
        UpdateFacilityReportStatusRequest request =
                UpdateFacilityReportStatusRequest.builder().status("Closed").build();

        when(facilityReportRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> facilityReportService.updateReportStatus(99, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Facility report not found with id: 99");
    }
}
