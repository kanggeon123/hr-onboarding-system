package org.beaconfire.housingservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.beaconfire.housingservice.dto.CreateFacilityRequest;
import org.beaconfire.housingservice.dto.FacilityResponse;
import org.beaconfire.housingservice.dto.UpdateFacilityRequest;
import org.beaconfire.housingservice.exception.GlobalExceptionHandler;
import org.beaconfire.housingservice.service.FacilityService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class FacilityControllerTest {

    @Mock private FacilityService facilityService;

    @InjectMocks private FacilityController facilityController;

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
                .standaloneSetup(facilityController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .setValidator(validator)
                .build();
    }

    // ─────────────────────── POST /houses/{houseId}/facilities ───────────────────────

    @Test
    void createFacility_returns200_whenValidRequest() throws Exception {
        CreateFacilityRequest request = CreateFacilityRequest.builder()
                .type("Washer").description("In-unit washer").quantity(1).build();

        FacilityResponse response = FacilityResponse.builder()
                .facilityId(1).type("Washer").description("In-unit washer").quantity(1).build();

        when(facilityService.createFacility(eq(1), any(CreateFacilityRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/houses/1/facilities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.facilityId").value(1))
                .andExpect(jsonPath("$.type").value("Washer"))
                .andExpect(jsonPath("$.description").value("In-unit washer"))
                .andExpect(jsonPath("$.quantity").value(1));
    }

    @Test
    void createFacility_returns400_whenTypeIsBlank() throws Exception {
        CreateFacilityRequest request = CreateFacilityRequest.builder()
                .type("")              // @NotBlank 应拒绝
                .quantity(1).build();

        mockMvc.perform(post("/houses/1/facilities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createFacility_returns400_whenQuantityIsNegative() throws Exception {
        CreateFacilityRequest request = CreateFacilityRequest.builder()
                .type("Washer")
                .quantity(-1).build();    // @Min(0) 应拒绝

        mockMvc.perform(post("/houses/1/facilities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createFacility_returns400_whenQuantityIsNull() throws Exception {
        CreateFacilityRequest request = CreateFacilityRequest.builder()
                .type("Washer")
                .quantity(null).build();   // @NotNull 应拒绝

        mockMvc.perform(post("/houses/1/facilities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createFacility_returns400_whenServiceThrowsRuntimeException() throws Exception {
        CreateFacilityRequest request = CreateFacilityRequest.builder()
                .type("Washer").quantity(1).build();

        when(facilityService.createFacility(eq(99), any()))
                .thenThrow(new RuntimeException("House not found with id: 99"));

        mockMvc.perform(post("/houses/99/facilities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("House not found with id: 99"));
    }

    // ─────────────────────── PUT /facilities/{facilityId} ───────────────────────

    @Test
    void updateFacility_returns200_whenValidRequest() throws Exception {
        UpdateFacilityRequest request = UpdateFacilityRequest.builder()
                .type("Dryer").description("Updated dryer").quantity(2).build();

        FacilityResponse response = FacilityResponse.builder()
                .facilityId(1).type("Dryer").description("Updated dryer").quantity(2).build();

        when(facilityService.updateFacility(eq(1), any(UpdateFacilityRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/facilities/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.facilityId").value(1))
                .andExpect(jsonPath("$.type").value("Dryer"))
                .andExpect(jsonPath("$.quantity").value(2));
    }

    @Test
    void updateFacility_returns400_whenTypeIsBlank() throws Exception {
        UpdateFacilityRequest request = UpdateFacilityRequest.builder()
                .type("").quantity(1).build();   // @NotBlank 应拒绝

        mockMvc.perform(put("/facilities/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateFacility_returns400_whenServiceThrowsRuntimeException() throws Exception {
        UpdateFacilityRequest request = UpdateFacilityRequest.builder()
                .type("Washer").quantity(1).build();

        when(facilityService.updateFacility(eq(99), any()))
                .thenThrow(new RuntimeException("Facility not found with id: 99"));

        mockMvc.perform(put("/facilities/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Facility not found with id: 99"));
    }

    // ─────────────────────── DELETE /facilities/{facilityId} ───────────────────────

    @Test
    void deleteFacility_returns200_whenFacilityExists() throws Exception {
        doNothing().when(facilityService).deleteFacility(1);

        mockMvc.perform(delete("/facilities/1"))
                .andExpect(status().isOk());

        verify(facilityService).deleteFacility(1);
    }

    @Test
    void deleteFacility_returns400_whenServiceThrowsRuntimeException() throws Exception {
        doThrow(new RuntimeException("Facility not found with id: 99"))
                .when(facilityService).deleteFacility(99);

        mockMvc.perform(delete("/facilities/99"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Facility not found with id: 99"));
    }
}
