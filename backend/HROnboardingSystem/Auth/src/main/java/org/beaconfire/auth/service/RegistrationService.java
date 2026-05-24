package org.beaconfire.auth.service;

import org.beaconfire.auth.dto.RegisterRequest;
import org.beaconfire.auth.entity.RegistrationToken;
import org.beaconfire.auth.entity.Role;
import org.beaconfire.auth.entity.User;
import org.beaconfire.auth.entity.UserRole;
import org.beaconfire.auth.exception.EmailAlreadyExistsException;
import org.beaconfire.auth.exception.InvalidTokenException;
import org.beaconfire.auth.repository.RegistrationTokenRepository;
import org.beaconfire.auth.repository.RoleRepository;
import org.beaconfire.auth.repository.UserRepository;
import org.beaconfire.auth.repository.UserRoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RegistrationService {

    private final RegistrationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(RegistrationTokenRepository tokenRepository,
                               UserRepository userRepository,
                               RoleRepository roleRepository,
                               UserRoleRepository userRoleRepository,
                               PasswordEncoder passwordEncoder) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean validateToken(String token) {
        return tokenRepository
                .findByTokenAndExpirationDateGreaterThanEqual(token, LocalDateTime.now())
                .isPresent();
    }

    @Transactional
    public void register(RegisterRequest request) {
        // 1. unique email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        // 2. save the new user
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .activeFlag(1)
                .build();
        User savedUser = userRepository.save(user);

        // 3. usr role
        Role role = roleRepository.findByRoleName("EMPLOYEE")
                .orElseThrow(() -> new RuntimeException("Default role EMPLOYEE not found in database"));

        // 4. userRole table
        UserRole userRole = UserRole.builder()
                .userId(savedUser.getId())
                .roleId(role.getId())
                .activeFlag(1)
                .build();
        userRoleRepository.save(userRole);
    }
}
