package org.beaconfire.housingservice.service;

import org.beaconfire.housingservice.dto.FacilityResponse;
import org.beaconfire.housingservice.dto.HouseDetailResponse;
import org.beaconfire.housingservice.dto.HouseListResponse;
import org.beaconfire.housingservice.entity.Facility;
import org.beaconfire.housingservice.entity.House;
import org.beaconfire.housingservice.repository.FacilityRepository;
import org.beaconfire.housingservice.repository.HouseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HouseService {

    private final HouseRepository houseRepository;
    private final FacilityRepository facilityRepository;

    public HouseService(HouseRepository houseRepository,
                        FacilityRepository facilityRepository) {
        this.houseRepository = houseRepository;
        this.facilityRepository = facilityRepository;
    }

    @Transactional(readOnly = true)
    public List<HouseListResponse> getAllHouses() {
        return houseRepository.findAll()
                .stream()
                .map(this::mapToHouseListResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public HouseDetailResponse getHouseDetail(Long houseId) {
        House house = houseRepository.findById(houseId)
                .orElseThrow(() -> new RuntimeException("House not found with id: " + houseId));

        List<Facility> facilities = facilityRepository.findByHouseId(houseId);

        List<FacilityResponse> facilityResponses = facilities.stream()
                .map(this::mapToFacilityResponse)
                .toList();

        return HouseDetailResponse.builder()
                .houseId(house.getId())
                .address(house.getAddress())
                .maxOccupant(house.getMaxOccupant())
                .landlordFullName(house.getLandlord().getFirstName() + " " + house.getLandlord().getLastName())
                .landlordPhone(house.getLandlord().getCellPhone())
                .landlordEmail(house.getLandlord().getEmail())
                .facilities(facilityResponses)
                .build();
    }

    private HouseListResponse mapToHouseListResponse(House house) {
        return HouseListResponse.builder()
                .houseId(house.getId())
                .address(house.getAddress())
                .maxOccupant(house.getMaxOccupant())
                .landlordFullName(
                        house.getLandlord().getFirstName() + " " + house.getLandlord().getLastName()
                )
                .landlordPhone(house.getLandlord().getCellPhone())
                .landlordEmail(house.getLandlord().getEmail())
                .build();
    }

    private FacilityResponse mapToFacilityResponse(Facility facility) {
        return FacilityResponse.builder()
                .facilityId(facility.getId())
                .type(facility.getType())
                .description(facility.getDescription())
                .quantity(facility.getQuantity())
                .build();
    }
}