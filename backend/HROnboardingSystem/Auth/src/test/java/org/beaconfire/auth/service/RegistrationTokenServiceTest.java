package org.beaconfire.auth.service;

import org.beaconfire.auth.dto.GenerateTokenRequest;
import org.beaconfire.auth.dto.TokenResponse;
import org.beaconfire.auth.dto.ValidateTokenResponse;
import org.beaconfire.auth.entity.RegistrationToken;
import org.beaconfire.auth.repository.RegistrationTokenRepository;
import org.beaconfire.auth.repository.UserRepository;
import org.beaconfire.auth.security.AuthUserPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationTokenServiceTest {

    @Mock
    private RegistrationTokenRepository registrationTokenRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RegistrationTokenService registrationTokenService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(registrationTokenService, "validityHours", 3);
        ReflectionTestUtils.setField(registrationTokenService, "frontendRegistrationUrl", "http://localhost:5173/register");

        AuthUserPrincipal hrPrincipal = new AuthUserPrincipal(
                org.beaconfire.auth.entity.User.builder()
                        .id(1L)
                        .username("hr_admin")
                        .email("hr@test.com")
                        .password("x")
                        .activeFlag(true)
                        .build(),
                java.util.Collections.singletonList("HR")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(hrPrincipal, null, hrPrincipal.getAuthorities())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void generateTokenCreatesRegistrationLink() {
        GenerateTokenRequest request = new GenerateTokenRequest();
        request.setEmail("hire@test.com");

        when(userRepository.existsByEmailIgnoreCase("hire@test.com")).thenReturn(false);
        when(registrationTokenRepository.save(any(RegistrationToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TokenResponse response = registrationTokenService.generateToken(request);

        assertEquals("hire@test.com", response.getEmail());
        assertNotNull(response.getToken());
        assertTrue(response.getRegistrationLink().contains("token="));
        verify(registrationTokenRepository).deleteByEmailIgnoreCase("hire@test.com");
    }

    @Test
    void validateTokenReturnsValidForActiveToken() {
        RegistrationToken token = RegistrationToken.builder()
                .token("abc")
                .email("hire@test.com")
                .expirationDate(LocalDateTime.now().plusHours(1))
                .createBy(1L)
                .build();

        when(registrationTokenRepository.findByToken("abc")).thenReturn(Optional.of(token));
        when(userRepository.existsByEmailIgnoreCase("hire@test.com")).thenReturn(false);

        ValidateTokenResponse response = registrationTokenService.validateToken("abc", "hire@test.com");

        assertTrue(response.isValid());
        assertEquals("hire@test.com", response.getEmail());
    }

    @Test
    void validateTokenReturnsInvalidWhenExpired() {
        RegistrationToken token = RegistrationToken.builder()
                .token("abc")
                .email("hire@test.com")
                .expirationDate(LocalDateTime.now().minusHours(1))
                .createBy(1L)
                .build();

        when(registrationTokenRepository.findByToken("abc")).thenReturn(Optional.of(token));

        ValidateTokenResponse response = registrationTokenService.validateToken("abc", null);

        assertFalse(response.isValid());
    }
}
