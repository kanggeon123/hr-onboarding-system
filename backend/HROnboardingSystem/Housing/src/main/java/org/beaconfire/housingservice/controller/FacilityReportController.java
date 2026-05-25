package org.beaconfire.housingservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.beaconfire.housingservice.dto.*;
import org.beaconfire.housingservice.service.FacilityReportService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Facility Report",
        description = "Facility report management APIs"
)
@RestController
public class FacilityReportController {

    private final FacilityReportService facilityReportService;

    public FacilityReportController(FacilityReportService facilityReportService) {
        this.facilityReportService = facilityReportService;
    }

    @Operation(summary = "Get reports by house ID with pagination")
    @GetMapping("/houses/{houseId}/reports")
    public PagedResponse<FacilityReportResponse> getReportsByHouseId(
            @PathVariable Integer houseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return facilityReportService.getReportsByHouseId(houseId, page, size);
    }

    @Operation(summary = "Get facility report by ID")
    @GetMapping("/reports/{reportId}")
    public FacilityReportResponse getReportById(@PathVariable Integer reportId) {
        return facilityReportService.getReportById(reportId);
    }

    @Operation(summary = "Create facility report")
    @PostMapping("/reports")
    public FacilityReportResponse createReport(
            @Valid @RequestBody CreateFacilityReportRequest request
    ) {
        return facilityReportService.createReport(request);
    }

    @Operation(summary = "Add comment to facility report")
    @PostMapping("/reports/{reportId}/comments")
    public FacilityReportDetailResponse addComment(
            @PathVariable Integer reportId,
            @Valid @RequestBody CreateFacilityReportCommentRequest request
    ) {
        return facilityReportService.addComment(reportId, request);
    }

    @Operation(summary = "Update comment")
    @PutMapping("/comments/{commentId}")
    public FacilityReportDetailResponse updateComment(
            @PathVariable Integer commentId,
            @Valid @RequestBody UpdateFacilityReportCommentRequest request
    ) {
        return facilityReportService.updateComment(commentId, request);
    }

    @PreAuthorize("hasRole('HR')")
    @Operation(summary = "Update facility report status")
    @PutMapping("/reports/{reportId}/status")
    public FacilityReportResponse updateReportStatus(
            @PathVariable Integer reportId,
            @Valid @RequestBody UpdateFacilityReportStatusRequest request
    ) {
        return facilityReportService.updateReportStatus(reportId, request);
    }
}