package org.beaconfire.auth.service;

import org.beaconfire.auth.dto.LoginRequest;
import org.beaconfire.auth.dto.LoginResponse;
import org.beaconfire.auth.dto.RegisterRequest;
import org.beaconfire.auth.dto.RegisterResponse;
import org.beaconfire.auth.entity.Role;
import org.beaconfire.auth.entity.User;
import org.beaconfire.auth.exception.AuthException;
import org.beaconfire.auth.repository.RoleRepository;
import org.beaconfire.auth.repository.UserRepository;
import org.beaconfire.auth.repository.UserRoleRepository;
import org.beaconfire.auth.security.AuthUserPrincipal;
import org.beaconfire.auth.security.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private CustomUserDetailsService userDetailsService;
    @Mock
    private JwtService jwtService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private UserRoleRepository userRoleRepository;
    @Mock
    private RegistrationTokenService registrationTokenService;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void loginReturnsToken() {
        LoginRequest request = new LoginRequest();
        request.setUsernameOrEmail("hr_admin");
        request.setPassword("password");

        AuthUserPrincipal principal = new AuthUserPrincipal(
                User.builder().id(1L).username("hr_admin").email("hr@test.com").password("x").activeFlag(true).build(),
                Collections.singletonList("HR")
        );

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        when(jwtService.generateToken(principal)).thenReturn("jwt-token");

        LoginResponse response = authService.login(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals(1L, response.getUserId());
        assertEquals("HR", response.getRoles().get(0));
    }

    @Test
    void registerFailsWhenUsernameExists() {
        RegisterRequest request = new RegisterRequest();
        request.setToken("token");
        request.setUsername("newuser");
        request.setEmail("new@test.com");
        request.setPassword("password123");

        doNothing().when(registrationTokenService).validateTokenForRegistration("token", "new@test.com");
        when(userRepository.existsByUsernameIgnoreCase("newuser")).thenReturn(true);

        assertThrows(AuthException.class, () -> authService.register(request));
    }

    @Test
    void registerCreatesEmployee() {
        RegisterRequest request = new RegisterRequest();
        request.setToken("token");
        request.setUsername("newuser");
        request.setEmail("new@test.com");
        request.setPassword("password123");

        Role employeeRole = Role.builder().id(2L).roleName("EMPLOYEE").build();
        User savedUser = User.builder().id(10L).username("newuser").email("new@test.com").build();

        doNothing().when(registrationTokenService).validateTokenForRegistration("token", "new@test.com");
        when(userRepository.existsByUsernameIgnoreCase("newuser")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("new@test.com")).thenReturn(false);
        when(roleRepository.findByRoleNameIgnoreCase("EMPLOYEE")).thenReturn(Optional.of(employeeRole));
        when(passwordEncoder.encode("password123")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        RegisterResponse response = authService.register(request);

        assertEquals(10L, response.getUserId());
        verify(userRoleRepository).save(any());
        verify(registrationTokenService).consumeToken("token");
    }
}
