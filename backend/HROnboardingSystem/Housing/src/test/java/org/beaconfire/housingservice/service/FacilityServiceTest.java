package org.beaconfire.housingservice.service;

import org.beaconfire.housingservice.dto.CreateFacilityRequest;
import org.beaconfire.housingservice.dto.FacilityResponse;
import org.beaconfire.housingservice.dto.UpdateFacilityRequest;
import org.beaconfire.housingservice.entity.Facility;
import org.beaconfire.housingservice.entity.House;
import org.beaconfire.housingservice.entity.Landlord;
import org.beaconfire.housingservice.repository.FacilityRepository;
import org.beaconfire.housingservice.repository.HouseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FacilityServiceTest {

    @Mock private FacilityRepository facilityRepository;
    @Mock private HouseRepository houseRepository;

    @InjectMocks private FacilityService facilityService;

    private House house;
    private Facility facility;

    @BeforeEach
    void setUp() {
        Landlord landlord = Landlord.builder()
                .id(1).firstName("John").lastName("Doe")
                .email("john@example.com").cellPhone("123")
                .build();

        house = House.builder()
                .id(1).landlord(landlord).address("123 Main St").maxOccupant(4)
                .build();

        facility = Facility.builder()
                .id(1).house(house).type("Washer").description("In-unit washer").quantity(1)
                .build();
    }

    // ─────────────────────── createFacility ───────────────────────

    @Test
    void createFacility_returnsFacilityResponse_whenHouseExists() {
        CreateFacilityRequest request = CreateFacilityRequest.builder()
                .type("Dryer").description("In-unit dryer").quantity(1).build();

        Facility saved = Facility.builder()
                .id(2).house(house).type("Dryer").description("In-unit dryer").quantity(1).build();

        when(houseRepository.findById(1)).thenReturn(Optional.of(house));
        when(facilityRepository.save(any(Facility.class))).thenReturn(saved);

        FacilityResponse result = facilityService.createFacility(1, request);

        assertThat(result.getFacilityId()).isEqualTo(2);
        assertThat(result.getType()).isEqualTo("Dryer");
        assertThat(result.getDescription()).isEqualTo("In-unit dryer");
        assertThat(result.getQuantity()).isEqualTo(1);
        verify(facilityRepository).save(any(Facility.class));
    }

    @Test
    void createFacility_throwsRuntimeException_whenHouseNotFound() {
        when(houseRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> facilityService.createFacility(99,
                CreateFacilityRequest.builder().type("Washer").quantity(1).build()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("House not found with id: 99");

        verify(facilityRepository, never()).save(any());
    }

    // ─────────────────────── updateFacility ───────────────────────

    @Test
    void updateFacility_updatesFieldsAndReturnsResponse_whenFacilityExists() {
        UpdateFacilityRequest request = UpdateFacilityRequest.builder()
                .type("Dishwasher").description("Updated").quantity(2).build();

        Facility updated = Facility.builder()
                .id(1).house(house).type("Dishwasher").description("Updated").quantity(2).build();

        when(facilityRepository.findById(1)).thenReturn(Optional.of(facility));
        when(facilityRepository.save(facility)).thenReturn(updated);

        FacilityResponse result = facilityService.updateFacility(1, request);

        assertThat(result.getFacilityId()).isEqualTo(1);
        assertThat(result.getType()).isEqualTo("Dishwasher");
        assertThat(result.getDescription()).isEqualTo("Updated");
        assertThat(result.getQuantity()).isEqualTo(2);
        // 验证字段已被设置到实体上
        assertThat(facility.getType()).isEqualTo("Dishwasher");
        assertThat(facility.getQuantity()).isEqualTo(2);
        verify(facilityRepository).save(facility);
    }

    @Test
    void updateFacility_throwsRuntimeException_whenFacilityNotFound() {
        when(facilityRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> facilityService.updateFacility(99,
                UpdateFacilityRequest.builder().type("X").quantity(1).build()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Facility not found with id: 99");

        verify(facilityRepository, never()).save(any());
    }

    // ─────────────────────── deleteFacility ───────────────────────

    @Test
    void deleteFacility_callsDeleteOnRepository_whenFacilityExists() {
        when(facilityRepository.findById(1)).thenReturn(Optional.of(facility));

        facilityService.deleteFacility(1);

        verify(facilityRepository).delete(facility);
    }

    @Test
    void deleteFacility_throwsRuntimeException_whenFacilityNotFound() {
        when(facilityRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> facilityService.deleteFacility(99))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Facility not found with id: 99");

        verify(facilityRepository, never()).delete(any());
    }
}
