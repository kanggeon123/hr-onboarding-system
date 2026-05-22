package org.beaconfire.housingservice.controller;

import org.beaconfire.housingservice.dto.HouseDetailResponse;
import org.beaconfire.housingservice.dto.HouseListResponse;
import org.beaconfire.housingservice.service.HouseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/houses")
public class HouseController {

    private final HouseService houseService;

    public HouseController(HouseService houseService) {
        this.houseService = houseService;
    }

    @GetMapping
    public List<HouseListResponse> getAllHouses() {
        return houseService.getAllHouses();
    }

    @GetMapping("/{houseId}")
    public HouseDetailResponse getHouseDetail(@PathVariable Long houseId) {
        return houseService.getHouseDetail(houseId);
    }
    
}