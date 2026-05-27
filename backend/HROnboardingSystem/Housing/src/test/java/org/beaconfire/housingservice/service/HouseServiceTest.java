package org.beaconfire.housingservice.service;

import org.beaconfire.housingservice.document.Employee;
import org.beaconfire.housingservice.dto.*;
import org.beaconfire.housingservice.entity.Facility;
import org.beaconfire.housingservice.entity.House;
import org.beaconfire.housingservice.entity.Landlord;
import org.beaconfire.housingservice.feign.EmployeeClient;
import org.beaconfire.housingservice.repository.FacilityRepository;
import org.beaconfire.housingservice.repository.HouseRepository;
import org.beaconfire.housingservice.repository.LandlordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HouseServiceTest {

    @Mock private HouseRepository houseRepository;
    @Mock private FacilityRepository facilityRepository;
    @Mock private LandlordRepository landlordRepository;
    @Mock private RestTemplate restTemplate;
    @Mock private EmployeeClient employeeClient;

    @InjectMocks private HouseService houseService;

    private Landlord landlord;
    private House house;
    private Facility facility;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(houseService, "employeeServiceUrl", "http://employee-service");

        landlord = Landlord.builder()
                .id(1)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .cellPhone("1234567890")
                .build();

        house = House.builder()
                .id(1)
                .landlord(landlord)
                .address("123 Main St")
                .maxOccupant(4)
                .build();

        facility = Facility.builder()
                .id(1)
                .house(house)
                .type("Washer")
                .description("In-unit washer")
                .quantity(1)
                .build();
    }

    // ─────────────────────── getAllHouses ───────────────────────

    @Test
    void getAllHouses_returnsEmptyList_whenNoHousesExist() {
        when(houseRepository.findAll()).thenReturn(Collections.emptyList());

        List<HouseListResponse> result = houseService.getAllHouses();

        assertThat(result).isEmpty();
    }

    @Test
    void getAllHouses_returnsMappedList_whenHousesExist() {
        when(houseRepository.findAll()).thenReturn(List.of(house));

        List<HouseListResponse> result = houseService.getAllHouses();

        assertThat(result).hasSize(1);
        HouseListResponse resp = result.get(0);
        assertThat(resp.getHouseId()).isEqualTo(1);
        assertThat(resp.getAddress()).isEqualTo("123 Main St");
        assertThat(resp.getMaxOccupant()).isEqualTo(4);
        assertThat(resp.getLandlordFullName()).isEqualTo("John Doe");
        assertThat(resp.getLandlordEmail()).isEqualTo("john.doe@example.com");
        assertThat(resp.getLandlordPhone()).isEqualTo("1234567890");
    }

    // ─────────────────────── getHouseDetail ───────────────────────

    @Test
    void getHouseDetail_returnsResponse_whenHouseExists() {
        ResidentResponse resident = ResidentResponse.builder()
                .id("emp1").firstName("Alice").lastName("Smith").build();

        when(houseRepository.findById(1)).thenReturn(Optional.of(house));
        when(facilityRepository.findByHouseId(1)).thenReturn(List.of(facility));
        when(restTemplate.getForEntity(anyString(), eq(ResidentResponse[].class)))
                .thenReturn(ResponseEntity.ok(new ResidentResponse[]{resident}));

        HouseDetailResponse result = houseService.getHouseDetail(1);

        assertThat(result.getHouseId()).isEqualTo(1);
        assertThat(result.getAddress()).isEqualTo("123 Main St");
        assertThat(result.getMaxOccupant()).isEqualTo(4);
        assertThat(result.getLandlordFullName()).isEqualTo("John Doe");
        assertThat(result.getFacilities()).hasSize(1);
        assertThat(result.getFacilities().get(0).getType()).isEqualTo("Washer");
        assertThat(result.getResidents()).hasSize(1);
    }

    @Test
    void getHouseDetail_throwsRuntimeException_whenHouseNotFound() {
        when(houseRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> houseService.getHouseDetail(99))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("House not found with id: 99");
    }

    // ─────────────────────── getResidentsByHouseId ───────────────────────

    @Test
    void getResidentsByHouseId_returnsResidents_whenHouseExistsAndServiceReturnsData() {
        ResidentResponse r1 = ResidentResponse.builder().id("e1").firstName("Alice").build();
        ResidentResponse r2 = ResidentResponse.builder().id("e2").firstName("Bob").build();

        when(houseRepository.findById(1)).thenReturn(Optional.of(house));
        when(restTemplate.getForEntity(anyString(), eq(ResidentResponse[].class)))
                .thenReturn(ResponseEntity.ok(new ResidentResponse[]{r1, r2}));

        List<ResidentResponse> result = houseService.getResidentsByHouseId(1L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getFirstName()).isEqualTo("Alice");
        assertThat(result.get(1).getFirstName()).isEqualTo("Bob");
    }

    @Test
    void getResidentsByHouseId_returnsEmptyList_whenResponseBodyIsNull() {
        when(houseRepository.findById(1)).thenReturn(Optional.of(house));
        when(restTemplate.getForEntity(anyString(), eq(ResidentResponse[].class)))
                .thenReturn(ResponseEntity.ok(null));

        List<ResidentResponse> result = houseService.getResidentsByHouseId(1L);

        assertThat(result).isEmpty();
    }

    @Test
    void getResidentsByHouseId_throwsRuntimeException_whenHouseNotFound() {
        when(houseRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> houseService.getResidentsByHouseId(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("House not found with id: 99");
    }

    // ─────────────────────── getRoommatesByEmployeeId ───────────────────────

    @Test
    void getRoommatesByEmployeeId_filtersOutCurrentEmployee() {
        ResidentResponse self     = ResidentResponse.builder().id("emp-self").firstName("Self").build();
        ResidentResponse roommate = ResidentResponse.builder().id("emp-other").firstName("Other").build();

        when(restTemplate.getForEntity(anyString(), eq(ResidentResponse[].class)))
                .thenReturn(ResponseEntity.ok(new ResidentResponse[]{self, roommate}));

        List<ResidentResponse> result = houseService.getRoommatesByEmployeeId("emp-self");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo("emp-other");
    }

    @Test
    void getRoommatesByEmployeeId_returnsEmptyList_whenResponseBodyIsNull() {
        when(restTemplate.getForEntity(anyString(), eq(ResidentResponse[].class)))
                .thenReturn(ResponseEntity.ok(null));

        List<ResidentResponse> result = houseService.getRoommatesByEmployeeId("emp-1");

        assertThat(result).isEmpty();
    }

    @Test
    void getRoommatesByEmployeeId_returnsAllWhenNoOneMatchesSelfId() {
        ResidentResponse r1 = ResidentResponse.builder().id("emp-a").firstName("Alice").build();
        ResidentResponse r2 = ResidentResponse.builder().id("emp-b").firstName("Bob").build();

        when(restTemplate.getForEntity(anyString(), eq(ResidentResponse[].class)))
                .thenReturn(ResponseEntity.ok(new ResidentResponse[]{r1, r2}));

        // Looking up roommates for emp-unknown — none of the results match, so all are returned
        List<ResidentResponse> result = houseService.getRoommatesByEmployeeId("emp-unknown");

        assertThat(result).hasSize(2);
    }

    // ─────────────────────── getMyHouse ───────────────────────

    @Test
    void getMyHouse_returnsHouseDetail_whenEmployeeHasHouseAssigned() {
        Employee employee = new Employee();
        employee.setUserId("user-1");
        employee.setHouseId("1");

        when(employeeClient.getEmployeeByUserId("user-1")).thenReturn(ResponseEntity.ok(employee));
        when(houseRepository.findById(1)).thenReturn(Optional.of(house));
        when(facilityRepository.findByHouseId(1)).thenReturn(Collections.emptyList());
        when(restTemplate.getForEntity(anyString(), eq(ResidentResponse[].class)))
                .thenReturn(ResponseEntity.ok(new ResidentResponse[]{}));

        HouseDetailResponse result = houseService.getMyHouse("user-1");

        assertThat(result.getHouseId()).isEqualTo(1);
        assertThat(result.getUserId()).isEqualTo("user-1");
        assertThat(result.getAddress()).isEqualTo("123 Main St");
    }

    @Test
    void getMyHouse_throwsResponseStatusException_whenEmployeeHasNoHouseId() {
        Employee employee = new Employee();
        employee.setUserId("user-2");
        employee.setHouseId(null);

        when(employeeClient.getEmployeeByUserId("user-2")).thenReturn(ResponseEntity.ok(employee));

        assertThatThrownBy(() -> houseService.getMyHouse("user-2"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("No house has been assigned");
    }

    @Test
    void getMyHouse_throwsResponseStatusException_whenEmployeeHouseIdIsBlank() {
        Employee employee = new Employee();
        employee.setUserId("user-3");
        employee.setHouseId("   ");

        when(employeeClient.getEmployeeByUserId("user-3")).thenReturn(ResponseEntity.ok(employee));

        assertThatThrownBy(() -> houseService.getMyHouse("user-3"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("No house has been assigned");
    }

    // ─────────────────────── createHouse ───────────────────────

    @Test
    void createHouse_createsNewLandlord_whenEmailNotExists() {
        CreateHouseRequest request = CreateHouseRequest.builder()
                .address("456 Oak Ave")
                .maxOccupant(3)
                .landlordFirstName("Jane")
                .landlordLastName("Smith")
                .landlordEmail("jane.smith@example.com")
                .landlordPhone("9876543210")
                .build();

        Landlord newLandlord = Landlord.builder()
                .id(2).firstName("Jane").lastName("Smith")
                .email("jane.smith@example.com").cellPhone("9876543210")
                .build();
        House newHouse = House.builder()
                .id(2).landlord(newLandlord).address("456 Oak Ave").maxOccupant(3)
                .build();

        when(landlordRepository.findByEmail("jane.smith@example.com")).thenReturn(Optional.empty());
        when(landlordRepository.save(any(Landlord.class))).thenReturn(newLandlord);
        when(houseRepository.save(any(House.class))).thenReturn(newHouse);

        HouseDetailResponse result = houseService.createHouse(request);

        assertThat(result.getAddress()).isEqualTo("456 Oak Ave");
        assertThat(result.getMaxOccupant()).isEqualTo(3);
        assertThat(result.getLandlordFullName()).isEqualTo("Jane Smith");
        assertThat(result.getLandlordEmail()).isEqualTo("jane.smith@example.com");
        assertThat(result.getFacilities()).isEmpty();
        assertThat(result.getResidents()).isEmpty();
        verify(landlordRepository).save(any(Landlord.class));
    }

    @Test
    void createHouse_reusesExistingLandlord_whenEmailAlreadyExists() {
        CreateHouseRequest request = CreateHouseRequest.builder()
                .address("789 Pine St")
                .maxOccupant(2)
                .landlordFirstName("John")
                .landlordLastName("Doe")
                .landlordEmail("john.doe@example.com")
                .landlordPhone("1234567890")
                .build();

        House newHouse = House.builder()
                .id(3).landlord(landlord).address("789 Pine St").maxOccupant(2)
                .build();

        when(landlordRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(landlord));
        when(houseRepository.save(any(House.class))).thenReturn(newHouse);

        HouseDetailResponse result = houseService.createHouse(request);

        assertThat(result.getLandlordFullName()).isEqualTo("John Doe");
        assertThat(result.getAddress()).isEqualTo("789 Pine St");
        // 已存在的房东不应重新保存
        verify(landlordRepository, never()).save(any(Landlord.class));
    }
}
