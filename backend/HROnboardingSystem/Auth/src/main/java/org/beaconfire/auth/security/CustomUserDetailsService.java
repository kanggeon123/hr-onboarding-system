package org.beaconfire.auth.security;

import lombok.RequiredArgsConstructor;
import org.beaconfire.auth.entity.User;
import org.beaconfire.auth.entity.UserRole;
import org.beaconfire.auth.exception.AuthException;
import org.beaconfire.auth.repository.UserRepository;
import org.beaconfire.auth.repository.UserRoleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(usernameOrEmail, usernameOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!Boolean.TRUE.equals(user.getActiveFlag())) {
            throw new AuthException("User account is inactive", HttpStatus.FORBIDDEN);
        }

        List<String> roles = userRoleRepository.findActiveRolesByUserId(user.getId()).stream()
                .map(UserRole::getRole)
                .map(role -> role.getRoleName().toUpperCase())
                .collect(Collectors.toList());

        if (roles.isEmpty()) {
            throw new AuthException("User has no assigned roles", HttpStatus.FORBIDDEN);
        }

        return new AuthUserPrincipal(user, roles);
    }
}
