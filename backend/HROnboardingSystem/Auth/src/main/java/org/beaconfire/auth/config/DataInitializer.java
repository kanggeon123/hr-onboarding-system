package org.beaconfire.auth.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.beaconfire.auth.entity.Role;
import org.beaconfire.auth.entity.User;
import org.beaconfire.auth.entity.UserRole;
import org.beaconfire.auth.repository.RoleRepository;
import org.beaconfire.auth.repository.UserRepository;
import org.beaconfire.auth.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    public static final String ROLE_HR = "HR";
    public static final String ROLE_EMPLOYEE = "EMPLOYEE";

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${auth.seed.hr.username}")
    private String hrUsername;

    @Value("${auth.seed.hr.password}")
    private String hrPassword;

    @Value("${auth.seed.hr.email}")
    private String hrEmail;

    @Override
    @Transactional
    public void run(String... args) {
        Role hrRole = ensureRole(ROLE_HR, "Human Resources role");
        ensureRole(ROLE_EMPLOYEE, "Employee role");
        ensureHrUser(hrRole);
    }

    private Role ensureRole(String roleName, String description) {
        return roleRepository.findByRoleNameIgnoreCase(roleName)
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .roleName(roleName)
                        .roleDescription(description)
                        .build()));
    }

    private void ensureHrUser(Role hrRole) {
        if (userRepository.existsByUsernameIgnoreCase(hrUsername)) {
            return;
        }

        User hrUser = userRepository.save(User.builder()
                .username(hrUsername)
                .email(hrEmail.toLowerCase())
                .password(passwordEncoder.encode(hrPassword))
                .build());

        userRoleRepository.save(UserRole.builder()
                .user(hrUser)
                .role(hrRole)
                .build());

        log.info("Seeded default HR account: username={}, email={}", hrUsername, hrEmail);
    }
}
