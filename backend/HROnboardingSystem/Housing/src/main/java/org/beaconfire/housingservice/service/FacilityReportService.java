package org.beaconfire.housingservice.service;

import org.beaconfire.housingservice.dto.*;
import org.beaconfire.housingservice.entity.Facility;
import org.beaconfire.housingservice.entity.FacilityReport;
import org.beaconfire.housingservice.entity.FacilityReportDetail;
import org.beaconfire.housingservice.repository.FacilityReportDetailRepository;
import org.beaconfire.housingservice.repository.FacilityReportRepository;
import org.beaconfire.housingservice.repository.FacilityRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FacilityReportService {

    private final FacilityReportRepository facilityReportRepository;
    private final FacilityReportDetailRepository facilityReportDetailRepository;
    private final FacilityRepository facilityRepository;

    public FacilityReportService(FacilityReportRepository facilityReportRepository,
                                 FacilityReportDetailRepository facilityReportDetailRepository,
                                 FacilityRepository facilityRepository) {
        this.facilityReportRepository = facilityReportRepository;
        this.facilityReportDetailRepository = facilityReportDetailRepository;
        this.facilityRepository = facilityRepository;
    }

    @Transactional(readOnly = true)
    public PagedResponse<FacilityReportResponse> getReportsByHouseId(
            Integer houseId,
            int page,
            int size
    ) {
        PageRequest pageRequest = PageRequest.of(page, size);

        Page<FacilityReport> reportPage =
                facilityReportRepository.findByFacilityHouseIdOrderByCreateDateDesc(
                        houseId,
                        pageRequest
                );

        List<FacilityReportResponse> reports = reportPage
                .getContent()
                .stream()
                .map(this::mapToReportResponse)
                .toList();

        return PagedResponse.<FacilityReportResponse>builder()
                .content(reports)
                .pageNumber(reportPage.getNumber())
                .pageSize(reportPage.getSize())
                .totalElements(reportPage.getTotalElements())
                .totalPages(reportPage.getTotalPages())
                .last(reportPage.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public FacilityReportResponse getReportById(Integer reportId) {
        FacilityReport report = facilityReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Facility report not found with id: " + reportId));

        return mapToReportResponse(report);
    }

    @Transactional
    public FacilityReportResponse createReport(CreateFacilityReportRequest request) {
        Facility facility = facilityRepository.findById(request.getFacilityId())
                .orElseThrow(() -> new RuntimeException("Facility not found with id: " + request.getFacilityId()));

        FacilityReport report = FacilityReport.builder()
                .facility(facility)
                .employeeId(request.getEmployeeId())
                .title(request.getTitle())
                .description(request.getDescription())
                .status("Open")
                .build();

        FacilityReport savedReport = facilityReportRepository.save(report);

        return mapToReportResponse(savedReport);
    }

    private FacilityReportResponse mapToReportResponse(FacilityReport report) {
        List<FacilityReportDetail> details =
                facilityReportDetailRepository.findByFacilityReportIdOrderByCreateDateAsc(report.getId());

        List<FacilityReportDetailResponse> commentResponses = details.stream()
                .map(this::mapToDetailResponse)
                .toList();

        return FacilityReportResponse.builder()
                .reportId(report.getId())
                .facilityId(report.getFacility().getId())
                .facilityType(report.getFacility().getType())
                .employeeId(report.getEmployeeId())
                .title(report.getTitle())
                .description(report.getDescription())
                .createDate(report.getCreateDate())
                .status(report.getStatus())
                .comments(commentResponses)
                .build();
    }

    private FacilityReportDetailResponse mapToDetailResponse(FacilityReportDetail detail) {
        return FacilityReportDetailResponse.builder()
                .detailId(detail.getId())
                .employeeId(detail.getEmployeeId())
                .comment(detail.getComment())
                .commentDate(
                        detail.getLastModificationDate() != null
                                ? detail.getLastModificationDate()
                                : detail.getCreateDate()
                )
                .build();
    }

    @Transactional
    public FacilityReportDetailResponse addComment(Integer reportId, CreateFacilityReportCommentRequest request) {
        FacilityReport report = facilityReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Facility report not found with id: " + reportId));

        FacilityReportDetail detail = FacilityReportDetail.builder()
                .facilityReport(report)
                .employeeId(request.getEmployeeId())
                .comment(request.getComment())
                .build();

        FacilityReportDetail savedDetail = facilityReportDetailRepository.save(detail);

        return mapToDetailResponse(savedDetail);
    }

    @Transactional
    public FacilityReportDetailResponse updateComment(Integer commentId, UpdateFacilityReportCommentRequest request) {
        FacilityReportDetail detail = facilityReportDetailRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found with id: " + commentId));

        if (!detail.getEmployeeId().equals(request.getEmployeeId())) {
            throw new RuntimeException("You can only update your own comment");
        }

        detail.setComment(request.getComment());

        FacilityReportDetail savedDetail = facilityReportDetailRepository.save(detail);

        return mapToDetailResponse(savedDetail);
    }

    @Transactional
    public FacilityReportResponse updateReportStatus(
            Integer reportId,
            UpdateFacilityReportStatusRequest request
    ) {

        FacilityReport report = facilityReportRepository.findById(reportId)
                .orElseThrow(() ->
                        new RuntimeException("Facility report not found with id: " + reportId));

        String status = request.getStatus();

        if (!status.equals("Open")
                && !status.equals("In Progress")
                && !status.equals("Closed")) {

            throw new RuntimeException(
                    "Status must be Open, In Progress, or Closed");
        }

        report.setStatus(status);

        FacilityReport savedReport = facilityReportRepository.save(report);

        return mapToReportResponse(savedReport);
    }
}