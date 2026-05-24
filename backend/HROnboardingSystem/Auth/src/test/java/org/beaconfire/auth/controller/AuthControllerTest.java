package org.beaconfire.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.beaconfire.auth.dto.RegisterRequest;
import org.beaconfire.auth.exception.EmailAlreadyExistsException;
import org.beaconfire.auth.service.RegistrationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        value = AuthController.class,
        excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class}
)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RegistrationService registrationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void validateTokenTest() throws Exception {
        when(registrationService.validateToken("good-token")).thenReturn(true);

        // GET /api/auth/registration/validate
        mockMvc.perform(get("/api/auth/registration/validate")
                        .param("token", "good-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Validate token successfully"))
                .andExpect(jsonPath("$.data.valid").value(true));
    }

    @Test
    void registerTest() throws Exception {
        doNothing().when(registrationService).register(any());

        // POST /api/auth/register
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildValidRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User has registered successfully."));
    }

    private RegisterRequest buildValidRequest() {
        RegisterRequest r = new RegisterRequest();
        r.setUsername("testuser");
        r.setEmail("test@example.com");
        r.setPassword("password123");
        r.setToken("valid-registration-token");
        return r;
    }
}
