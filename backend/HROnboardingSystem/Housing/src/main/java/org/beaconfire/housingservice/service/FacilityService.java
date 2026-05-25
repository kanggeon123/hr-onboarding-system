package org.beaconfire.housingservice.service;

import org.beaconfire.housingservice.dto.CreateFacilityRequest;
import org.beaconfire.housingservice.dto.FacilityResponse;
import org.beaconfire.housingservice.dto.UpdateFacilityRequest;
import org.beaconfire.housingservice.entity.Facility;
import org.beaconfire.housingservice.entity.House;
import org.beaconfire.housingservice.repository.FacilityRepository;
import org.beaconfire.housingservice.repository.HouseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacilityService {

    private final FacilityRepository facilityRepository;
    private final HouseRepository houseRepository;

    public FacilityService(FacilityRepository facilityRepository,
                           HouseRepository houseRepository) {
        this.facilityRepository = facilityRepository;
        this.houseRepository = houseRepository;
    }

    @Transactional
    public FacilityResponse createFacility(
            Integer houseId,
            CreateFacilityRequest request
    ) {

        House house = houseRepository.findById(houseId)
                .orElseThrow(() ->
                        new RuntimeException("House not found with id: " + houseId));

        Facility facility = Facility.builder()
                .house(house)
                .type(request.getType())
                .description(request.getDescription())
                .quantity(request.getQuantity())
                .build();

        Facility savedFacility = facilityRepository.save(facility);

        return mapToResponse(savedFacility);
    }

    @Transactional
    public FacilityResponse updateFacility(
            Integer facilityId,
            UpdateFacilityRequest request
    ) {

        Facility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() ->
                        new RuntimeException("Facility not found with id: " + facilityId));

        facility.setType(request.getType());
        facility.setDescription(request.getDescription());
        facility.setQuantity(request.getQuantity());

        Facility savedFacility = facilityRepository.save(facility);

        return mapToResponse(savedFacility);
    }

    @Transactional
    public void deleteFacility(Integer facilityId) {

        Facility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() ->
                        new RuntimeException("Facility not found with id: " + facilityId));

        facilityRepository.delete(facility);
    }

    private FacilityResponse mapToResponse(Facility facility) {

        return FacilityResponse.builder()
                .facilityId(facility.getId())
                .type(facility.getType())
                .description(facility.getDescription())
                .quantity(facility.getQuantity())
                .build();
    }
}