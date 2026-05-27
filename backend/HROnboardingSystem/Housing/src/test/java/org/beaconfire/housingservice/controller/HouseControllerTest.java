package org.beaconfire.housingservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.beaconfire.housingservice.dto.*;
import org.beaconfire.housingservice.exception.GlobalExceptionHandler;
import org.beaconfire.housingservice.service.HouseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class HouseControllerTest {

    @Mock private HouseService houseService;

    @InjectMocks private HouseController houseController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(houseController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .setValidator(validator)
                .build();
    }

    // ──────────────────────── 辅助方法 ────────────────────────

    private HouseListResponse buildListResponse() {
        return HouseListResponse.builder()
                .houseId(1).address("123 Main St").maxOccupant(4)
                .landlordFullName("John Doe")
                .landlordPhone("123-456-7890")
                .landlordEmail("john@example.com")
                .build();
    }

    private HouseDetailResponse buildDetailResponse() {
        return HouseDetailResponse.builder()
                .houseId(1).address("123 Main St").maxOccupant(4)
                .landlordFullName("John Doe")
                .landlordPhone("123-456-7890")
                .landlordEmail("john@example.com")
                .facilities(Collections.emptyList())
                .residents(Collections.emptyList())
                .build();
    }

    // ─────────────────────── GET /houses ───────────────────────

    @Test
    void getAllHouses_returns200_withListOfHouses() throws Exception {
        when(houseService.getAllHouses()).thenReturn(List.of(buildListResponse()));

        mockMvc.perform(get("/houses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].houseId").value(1))
                .andExpect(jsonPath("$[0].address").value("123 Main St"))
                .andExpect(jsonPath("$[0].landlordFullName").value("John Doe"));
    }

    @Test
    void getAllHouses_returns200_withEmptyList_whenNoHouses() throws Exception {
        when(houseService.getAllHouses()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/houses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ─────────────────────── GET /houses/{houseId} ───────────────────────

    @Test
    void getHouseDetail_returns200_whenHouseExists() throws Exception {
        when(houseService.getHouseDetail(1)).thenReturn(buildDetailResponse());

        mockMvc.perform(get("/houses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.houseId").value(1))
                .andExpect(jsonPath("$.address").value("123 Main St"))
                .andExpect(jsonPath("$.maxOccupant").value(4))
                .andExpect(jsonPath("$.landlordFullName").value("John Doe"));
    }

    @Test
    void getHouseDetail_returns400_whenServiceThrowsRuntimeException() throws Exception {
        when(houseService.getHouseDetail(99))
                .thenThrow(new RuntimeException("House not found with id: 99"));

        mockMvc.perform(get("/houses/99"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("House not found with id: 99"));
    }

    // ─────────────────────── GET /houses/my-house ───────────────────────

    @Test
    void getMyHouse_returns200_withUserIDParam() throws Exception {
        HouseDetailResponse response = buildDetailResponse();
        response.setUserId("user-1");

        when(houseService.getMyHouse("user-1")).thenReturn(response);

        mockMvc.perform(get("/houses/my-house").param("UserID", "user-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.houseId").value(1))
                .andExpect(jsonPath("$.userId").value("user-1"));
    }

    // ─────────────────────── POST /houses ───────────────────────

    @Test
    void createHouse_returns200_whenValidRequest() throws Exception {
        CreateHouseRequest request = CreateHouseRequest.builder()
                .address("456 Oak Ave")
                .maxOccupant(3)
                .landlordFirstName("Jane")
                .landlordLastName("Smith")
                .landlordEmail("jane@example.com")
                .landlordPhone("987-654-3210")
                .build();

        when(houseService.createHouse(any(CreateHouseRequest.class))).thenReturn(
                HouseDetailResponse.builder()
                        .houseId(2).address("456 Oak Ave").maxOccupant(3)
                        .landlordFullName("Jane Smith")
                        .landlordEmail("jane@example.com")
                        .facilities(Collections.emptyList())
                        .residents(Collections.emptyList())
                        .build());

        mockMvc.perform(post("/houses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.houseId").value(2))
                .andExpect(jsonPath("$.address").value("456 Oak Ave"))
                .andExpect(jsonPath("$.landlordFullName").value("Jane Smith"));
    }

    @Test
    void createHouse_returns400_whenAddressIsBlank() throws Exception {
        CreateHouseRequest request = CreateHouseRequest.builder()
                .address("")              // @NotBlank 应拒绝
                .maxOccupant(3)
                .landlordFirstName("Jane")
                .landlordLastName("Smith")
                .landlordEmail("jane@example.com")
                .build();

        mockMvc.perform(post("/houses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createHouse_returns400_whenMaxOccupantIsZero() throws Exception {
        CreateHouseRequest request = CreateHouseRequest.builder()
                .address("123 Main St")
                .maxOccupant(0)           // @Min(1) 应拒绝
                .landlordFirstName("Jane")
                .landlordLastName("Smith")
                .landlordEmail("jane@example.com")
                .build();

        mockMvc.perform(post("/houses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createHouse_returns400_whenLandlordEmailIsInvalid() throws Exception {
        CreateHouseRequest request = CreateHouseRequest.builder()
                .address("123 Main St")
                .maxOccupant(4)
                .landlordFirstName("Jane")
                .landlordLastName("Smith")
                .landlordEmail("not-an-email")   // @Email 应拒绝
                .build();

        mockMvc.perform(post("/houses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createHouse_returns400_whenLandlordFirstNameIsMissing() throws Exception {
        CreateHouseRequest request = CreateHouseRequest.builder()
                .address("123 Main St")
                .maxOccupant(4)
                .landlordFirstName("")    // @NotBlank 应拒绝
                .landlordLastName("Smith")
                .landlordEmail("jane@example.com")
                .build();

        mockMvc.perform(post("/houses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // ─────────────────────── GET /houses/{houseId}/residents ───────────────────────

    @Test
    void getResidentsByHouseId_returns200_withResidentList() throws Exception {
        ResidentResponse resident = ResidentResponse.builder()
                .id("e1").firstName("Alice").lastName("Smith")
                .email("alice@example.com").cellPhone("555-0001")
                .build();

        when(houseService.getResidentsByHouseId(1L)).thenReturn(List.of(resident));

        mockMvc.perform(get("/houses/1/residents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("e1"))
                .andExpect(jsonPath("$[0].firstName").value("Alice"));
    }

    @Test
    void getResidentsByHouseId_returns200_withEmptyList() throws Exception {
        when(houseService.getResidentsByHouseId(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/houses/1/residents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ─────────────────────── GET /houses/employees/{employeeId}/roommates ───────────────────────

    @Test
    void getRoommatesByEmployeeId_returns200_withRoommateList() throws Exception {
        ResidentResponse roommate = ResidentResponse.builder()
                .id("e2").firstName("Bob").lastName("Jones").build();

        when(houseService.getRoommatesByEmployeeId("emp-1")).thenReturn(List.of(roommate));

        mockMvc.perform(get("/houses/employees/emp-1/roommates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Bob"));
    }
}
