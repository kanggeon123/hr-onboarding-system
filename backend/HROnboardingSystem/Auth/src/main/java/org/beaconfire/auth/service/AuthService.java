package org.beaconfire.auth.service;

import lombok.RequiredArgsConstructor;
import org.beaconfire.auth.dto.LoginRequest;
import org.beaconfire.auth.dto.LoginResponse;
import org.beaconfire.auth.dto.RegisterRequest;
import org.beaconfire.auth.dto.RegisterResponse;
import org.beaconfire.auth.dto.UserProfileResponse;
import org.beaconfire.auth.entity.Role;
import org.beaconfire.auth.entity.User;
import org.beaconfire.auth.entity.UserRole;
import org.beaconfire.auth.exception.AuthException;
import org.beaconfire.auth.repository.RoleRepository;
import org.beaconfire.auth.repository.UserRepository;
import org.beaconfire.auth.repository.UserRoleRepository;
import org.beaconfire.auth.security.AuthUserPrincipal;
import org.beaconfire.auth.security.CustomUserDetailsService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    public static final String ROLE_EMPLOYEE = "EMPLOYEE";

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final RegistrationTokenService registrationTokenService;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail(), request.getPassword())
        );

        AuthUserPrincipal principal = (AuthUserPrincipal) authentication.getPrincipal();
        String token = jwtService.generateToken(principal);
        List<String> roles = principal.getAuthorities().stream()
                .map(authority -> authority.getAuthority().replace("ROLE_", ""))
                .collect(Collectors.toList());

        return LoginResponse.builder()
                .token(token)
                .userId(principal.getUserId())
                .username(principal.getUsername())
                .email(principal.getEmail())
                .roles(roles)
                .build();
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        registrationTokenService.validateTokenForRegistration(request.getToken(), request.getEmail());

        if (userRepository.existsByUsernameIgnoreCase(request.getUsername())) {
            throw new AuthException("Username already exists", HttpStatus.CONFLICT);
        }
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new AuthException("Email already exists", HttpStatus.CONFLICT);
        }

        Role employeeRole = roleRepository.findByRoleNameIgnoreCase(ROLE_EMPLOYEE)
                .orElseThrow(() -> new AuthException("Employee role is not configured", HttpStatus.INTERNAL_SERVER_ERROR));

        User user = User.builder()
                .username(request.getUsername().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();
        user = userRepository.save(user);

        UserRole userRole = UserRole.builder()
                .user(user)
                .role(employeeRole)
                .build();
        userRoleRepository.save(userRole);

        registrationTokenService.consumeToken(request.getToken());

        return RegisterResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .message("Registration successful. Please log in and complete onboarding.")
                .build();
    }

    public UserProfileResponse getCurrentUserProfile(String username) {
        AuthUserPrincipal principal = (AuthUserPrincipal) userDetailsService.loadUserByUsername(username);
        List<String> roles = principal.getAuthorities().stream()
                .map(authority -> authority.getAuthority().replace("ROLE_", ""))
                .collect(Collectors.toList());

        return UserProfileResponse.builder()
                .userId(principal.getUserId())
                .username(principal.getUsername())
                .email(principal.getEmail())
                .roles(roles)
                .active(principal.isEnabled())
                .build();
    }
}
