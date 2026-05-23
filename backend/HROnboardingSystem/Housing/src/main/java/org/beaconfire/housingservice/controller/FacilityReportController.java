package org.beaconfire.housingservice.controller;

import jakarta.validation.Valid;
import org.beaconfire.housingservice.dto.*;
import org.beaconfire.housingservice.service.FacilityReportService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class FacilityReportController {

    private final FacilityReportService facilityReportService;

    public FacilityReportController(FacilityReportService facilityReportService) {
        this.facilityReportService = facilityReportService;
    }

    @GetMapping("/houses/{houseId}/reports")
    public PagedResponse<FacilityReportResponse> getReportsByHouseId(
            @PathVariable Long houseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return facilityReportService.getReportsByHouseId(houseId, page, size);
    }

    @GetMapping("/reports/{reportId}")
    public FacilityReportResponse getReportById(@PathVariable Long reportId) {
        return facilityReportService.getReportById(reportId);
    }

    @PostMapping("/reports")
    public FacilityReportResponse createReport(
            @Valid @RequestBody CreateFacilityReportRequest request
    ) {
        return facilityReportService.createReport(request);
    }

    @PostMapping("/reports/{reportId}/comments")
    public FacilityReportDetailResponse addComment(
            @PathVariable Long reportId,
            @Valid @RequestBody CreateFacilityReportCommentRequest request
    ) {
        return facilityReportService.addComment(reportId, request);
    }

    @PutMapping("/comments/{commentId}")
    public FacilityReportDetailResponse updateComment(
            @PathVariable Long commentId,
            @Valid @RequestBody UpdateFacilityReportCommentRequest request
    ) {
        return facilityReportService.updateComment(commentId, request);
    }

    @PreAuthorize("hasRole('HR')")
    @PutMapping("/reports/{reportId}/status")
    public FacilityReportResponse updateReportStatus(
            @PathVariable Long reportId,
            @Valid @RequestBody UpdateFacilityReportStatusRequest request
    ) {
        return facilityReportService.updateReportStatus(reportId, request);
    }
}