package org.beaconfire.housingservice.controller;

import jakarta.validation.Valid;
import org.beaconfire.housingservice.dto.*;
import org.beaconfire.housingservice.service.FacilityReportService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class FacilityReportController {

    private final FacilityReportService facilityReportService;

    public FacilityReportController(FacilityReportService facilityReportService) {
        this.facilityReportService = facilityReportService;
    }

    @GetMapping("/houses/{houseId}/reports")
    public List<FacilityReportResponse> getReportsByHouseId(@PathVariable Long houseId) {
        return facilityReportService.getReportsByHouseId(houseId);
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
}