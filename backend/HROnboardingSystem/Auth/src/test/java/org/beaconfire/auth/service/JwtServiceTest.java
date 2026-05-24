package org.beaconfire.auth.service;

import org.beaconfire.auth.security.AuthUserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", "test-secret-key-for-jwt-signing-min-32-chars");
        ReflectionTestUtils.setField(jwtService, "expirationMs", 3600000L);
        jwtService.init();
    }

    @Test
    void generateAndValidateToken() {
        AuthUserPrincipal principal = new AuthUserPrincipal(
                buildUser(),
                Collections.singletonList("HR")
        );

        String token = jwtService.generateToken(principal);

        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
        assertEquals("employee1", jwtService.extractUsername(token));
    }

    private org.beaconfire.auth.entity.User buildUser() {
        return org.beaconfire.auth.entity.User.builder()
                .id(1L)
                .username("employee1")
                .email("employee1@test.com")
                .password("encoded")
                .activeFlag(true)
                .build();
    }
}
