package org.beaconfire.housingservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.beaconfire.housingservice.dto.CreateFacilityRequest;
import org.beaconfire.housingservice.dto.FacilityResponse;
import org.beaconfire.housingservice.dto.UpdateFacilityRequest;
import org.beaconfire.housingservice.service.FacilityService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Facility",
        description = "Facility management APIs"
)
@RestController
public class FacilityController {

    private final FacilityService facilityService;

    public FacilityController(FacilityService facilityService) {
        this.facilityService = facilityService;
    }

    @PreAuthorize("hasRole('HR')")
    @Operation(summary = "Create facility for a house")
    @PostMapping("/houses/{houseId}/facilities")
    public FacilityResponse createFacility(
            @PathVariable Integer houseId,
            @Valid @RequestBody CreateFacilityRequest request
    ) {
        return facilityService.createFacility(houseId, request);
    }

    @PreAuthorize("hasRole('HR')")
    @Operation(summary = "Update facility")
    @PutMapping("/facilities/{facilityId}")
    public FacilityResponse updateFacility(
            @PathVariable Integer facilityId,
            @Valid @RequestBody UpdateFacilityRequest request
    ) {
        return facilityService.updateFacility(facilityId, request);
    }

    @PreAuthorize("hasRole('HR')")
    @Operation(summary = "Delete facility")
    @DeleteMapping("/facilities/{facilityId}")
    public void deleteFacility(@PathVariable Integer facilityId) {
        facilityService.deleteFacility(facilityId);
    }
}