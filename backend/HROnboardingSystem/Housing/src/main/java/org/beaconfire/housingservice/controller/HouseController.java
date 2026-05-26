package org.beaconfire.housingservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.beaconfire.housingservice.dto.CreateHouseRequest;
import org.beaconfire.housingservice.dto.HouseDetailResponse;
import org.beaconfire.housingservice.dto.HouseListResponse;
import org.beaconfire.housingservice.dto.ResidentResponse;
import org.beaconfire.housingservice.service.HouseService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "House",
        description = "House management APIs"
)
@RestController
@RequestMapping("/houses")
public class HouseController {

    private final HouseService houseService;

    public HouseController(HouseService houseService) {
        this.houseService = houseService;
    }

    @Operation(summary = "Get all houses")
    @GetMapping
    public List<HouseListResponse> getAllHouses() {
        return houseService.getAllHouses();
    }

    @Operation(summary = "Get house detail by ID")
    @GetMapping("/{houseId}")
    public HouseDetailResponse getHouseDetail(@PathVariable Integer houseId) {
        return houseService.getHouseDetail(houseId);
    }

    @Operation(summary = "Get the house assigned to the currently logged-in employee")
    @GetMapping("/my-house")
    public HouseDetailResponse getMyHouse(
            @RequestParam("UserID") String userID
    ) {
        return houseService.getMyHouse(userID);
    }

    @PreAuthorize("hasRole('HR')")
    @Operation(summary = "Create a new house")
    @PostMapping
    public HouseDetailResponse createHouse(
            @Valid @RequestBody CreateHouseRequest request
    ) {
        return houseService.createHouse(request);
    }

    @GetMapping("/{houseId}/residents")
    public ResponseEntity<List<ResidentResponse>> getResidentsByHouseId(
            @PathVariable Long houseId
    ) {
        return ResponseEntity.ok(houseService.getResidentsByHouseId(houseId));
    }

    @GetMapping("/employees/{employeeId}/roommates")
    public ResponseEntity<List<ResidentResponse>> getRoommatesByEmployeeId(
            @PathVariable String employeeId
    ) {
        return ResponseEntity.ok(houseService.getRoommatesByEmployeeId(employeeId));
    }
}