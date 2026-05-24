package org.beaconfire.auth.service;

import org.beaconfire.auth.dto.RegisterRequest;
import org.beaconfire.auth.entity.RegistrationToken;
import org.beaconfire.auth.entity.Role;
import org.beaconfire.auth.entity.User;
import org.beaconfire.auth.entity.UserRole;
import org.beaconfire.auth.exception.EmailAlreadyExistsException;
import org.beaconfire.auth.repository.RegistrationTokenRepository;
import org.beaconfire.auth.repository.RoleRepository;
import org.beaconfire.auth.repository.UserRepository;
import org.beaconfire.auth.repository.UserRoleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock private RegistrationTokenRepository tokenRepository;
    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private UserRoleRepository userRoleRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private RegistrationService registrationService;

    @Test
    void validateTokenTest() {
        RegistrationToken token = RegistrationToken.builder()
                .id(1)
                .token("valid-token-uuid")
                .email("user@example.com")
                .expirationDate(LocalDateTime.now().plusDays(1))
                .createBy(100)
                .build();

        when(tokenRepository.findByTokenAndExpirationDateGreaterThanEqual(
                eq("valid-token-uuid"), any(LocalDateTime.class)))
                .thenReturn(Optional.of(token));

        boolean result = registrationService.validateToken("valid-token-uuid");

        assertThat(result).isTrue();
    }

    @Test
    void registerTest() {
        RegisterRequest request = buildRequest("john", "john@example.com", "pass123", "any-token");
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThatThrownBy(() -> registrationService.register(request))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .hasMessageContaining("john@example.com");

        // No User or UserRole must be persisted on a duplicate-email attempt
        verify(userRepository, never()).save(any());
        verify(userRoleRepository, never()).save(any());
    }

    private RegisterRequest buildRequest(String username, String email, String password, String token) {
        RegisterRequest r = new RegisterRequest();
        r.setUsername(username);
        r.setEmail(email);
        r.setPassword(password);
        r.setToken(token);
        return r;
    }
}
