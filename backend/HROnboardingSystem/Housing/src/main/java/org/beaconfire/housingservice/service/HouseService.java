package org.beaconfire.housingservice.service;

import org.beaconfire.housingservice.document.Employee;
import org.beaconfire.housingservice.document.Employee;
import org.beaconfire.housingservice.dto.*;
import org.beaconfire.housingservice.entity.Facility;
import org.beaconfire.housingservice.entity.House;
import org.beaconfire.housingservice.entity.Landlord;
import org.beaconfire.housingservice.feign.EmployeeClient;
import org.beaconfire.housingservice.repository.FacilityRepository;
import org.beaconfire.housingservice.repository.HouseRepository;
import org.beaconfire.housingservice.repository.LandlordRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HouseService {

    private final HouseRepository houseRepository;
    private final FacilityRepository facilityRepository;
    private final LandlordRepository landlordRepository;
    private final RestTemplate restTemplate;
    private final EmployeeClient employeeClient;

    @Value("${services.employee.url}")
    private String employeeServiceUrl;

    public HouseService(HouseRepository houseRepository,
                        FacilityRepository facilityRepository,
                        LandlordRepository landlordRepository,
                        RestTemplate restTemplate,
                        EmployeeClient employeeClient) {
        this.houseRepository = houseRepository;
        this.facilityRepository = facilityRepository;
        this.landlordRepository = landlordRepository;
        this.restTemplate = restTemplate;
        this.employeeClient = employeeClient;
    }

    @Transactional(readOnly = true)
    public List<HouseListResponse> getAllHouses() {
        return houseRepository.findAll()
                .stream()
                .map(this::mapToHouseListResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public HouseDetailResponse getHouseDetail(Integer houseId) {
        House house = houseRepository.findById(houseId)
                .orElseThrow(() -> new RuntimeException("House not found with id: " + houseId));

        List<Facility> facilities = facilityRepository.findByHouseId(houseId);

        List<FacilityResponse> facilityResponses = facilities.stream()
                .map(this::mapToFacilityResponse)
                .toList();
        List<ResidentResponse> residents = getResidentsByHouseId(houseId.longValue());

        return HouseDetailResponse.builder()
                .houseId(house.getId())
                .address(house.getAddress())
                .maxOccupant(house.getMaxOccupant())
                .landlordFullName(
                        house.getLandlord().getFirstName() + " " + house.getLandlord().getLastName())
                .landlordPhone(house.getLandlord().getCellPhone())
                .landlordEmail(house.getLandlord().getEmail())
                .facilities(facilityResponses)
                .residents(residents)
                .build();
    }

    @Transactional(readOnly = true)
    public List<ResidentResponse> getResidentsByHouseId(Long houseId) {
        houseRepository.findById(houseId.intValue())
                .orElseThrow(() -> new RuntimeException("House not found with id: " + houseId));

        ResponseEntity<ResidentResponse[]> response = restTemplate.getForEntity(
                employeeServiceUrl + "/employees/housing/house/" + houseId,
                ResidentResponse[].class
        );

        ResidentResponse[] residents = response.getBody();

        if (residents == null) {
            return Collections.emptyList();
        }

        return Arrays.asList(residents);
    }

    @Transactional(readOnly = true)
    public List<ResidentResponse> getRoommatesByEmployeeId(String employeeId) {
        ResponseEntity<ResidentResponse[]> response = restTemplate.getForEntity(
                employeeServiceUrl + "/employees/" + employeeId + "/roommates",
                ResidentResponse[].class
        );

        ResidentResponse[] roommates = response.getBody();

        if (roommates == null) {
            return Collections.emptyList();
        }

        return Arrays.stream(roommates)
                .filter(roommate -> !employeeId.equals(roommate.getId()))
                .collect(Collectors.toList());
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

    public HouseDetailResponse getMyHouse(String userID) {
        // Step 1: find the employee in MongoDB by userId
        Employee employee = employeeClient.getEmployeeByUserId(userID).getBody();

        System.out.println(employee);

        // Step 2: validate that a house has been assigned
        String houseIdStr = employee.getHouseId();
        if (houseIdStr == null || houseIdStr.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No house has been assigned to this employee yet"
            );
        }

        // Step 3: fetch house details from MySQL using the HouseID
        Integer houseId = Integer.parseInt(houseIdStr);
        HouseDetailResponse response = getHouseDetail(houseId);

        // Step 4: attach the employee's MongoDB _id to the response
        response.setUserId(employee.getUserId());
        return response;
    }

    @Transactional
    public HouseDetailResponse createHouse(CreateHouseRequest request) {
        Landlord landlord = landlordRepository.findByEmail(request.getLandlordEmail())
                .orElseGet(() -> landlordRepository.save(
                        Landlord.builder()
                                .firstName(request.getLandlordFirstName())
                                .lastName(request.getLandlordLastName())
                                .email(request.getLandlordEmail())
                                .cellPhone(request.getLandlordPhone())
                                .build()
                ));

        House savedHouse = houseRepository.save(
                House.builder()
                        .landlord(landlord)
                        .address(request.getAddress())
                        .maxOccupant(request.getMaxOccupant())
                        .build()
        );

        return HouseDetailResponse.builder()
                .houseId(savedHouse.getId())
                .address(savedHouse.getAddress())
                .maxOccupant(savedHouse.getMaxOccupant())
                .landlordFullName(landlord.getFirstName() + " " + landlord.getLastName())
                .landlordPhone(landlord.getCellPhone())
                .landlordEmail(landlord.getEmail())
                .facilities(Collections.emptyList())
                .residents(Collections.emptyList())
                .build();
    }
}