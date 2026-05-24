package org.beaconfire.auth.service;

import lombok.RequiredArgsConstructor;
import org.beaconfire.auth.dto.GenerateTokenRequest;
import org.beaconfire.auth.dto.TokenResponse;
import org.beaconfire.auth.dto.ValidateTokenResponse;
import org.beaconfire.auth.entity.RegistrationToken;
import org.beaconfire.auth.exception.AuthException;
import org.beaconfire.auth.repository.RegistrationTokenRepository;
import org.beaconfire.auth.repository.UserRepository;
import org.beaconfire.auth.security.AuthUserPrincipal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RegistrationTokenService {

    private final RegistrationTokenRepository registrationTokenRepository;
    private final UserRepository userRepository;

    @Value("${auth.registration-token.validity-hours}")
    private int validityHours;

    @Value("${auth.registration.frontend-url:http://localhost:5173/register}")
    private String frontendRegistrationUrl;

    @Transactional
    public TokenResponse generateToken(GenerateTokenRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new AuthException("A user with this email already exists", HttpStatus.CONFLICT);
        }

        registrationTokenRepository.deleteByEmailIgnoreCase(email);

        AuthUserPrincipal principal = getCurrentPrincipal();
        String tokenValue = UUID.randomUUID().toString().replace("-", "");
        LocalDateTime expirationDate = LocalDateTime.now().plusHours(validityHours);

        RegistrationToken token = RegistrationToken.builder()
                .token(tokenValue)
                .email(email)
                .expirationDate(expirationDate)
                .createBy(principal.getUserId())
                .build();
        registrationTokenRepository.save(token);

        String registrationLink = frontendRegistrationUrl + "?token=" + tokenValue + "&email=" + email;

        return TokenResponse.builder()
                .token(tokenValue)
                .email(email)
                .expirationDate(expirationDate)
                .registrationLink(registrationLink)
                .message("Registration token generated. Send this link to the new hire via EmailService.")
                .build();
    }

    public ValidateTokenResponse validateToken(String token, String email) {
        RegistrationToken registrationToken = registrationTokenRepository.findByToken(token)
                .orElse(null);

        if (registrationToken == null) {
            return invalidResponse("Invalid registration token");
        }

        if (email != null && !registrationToken.getEmail().equalsIgnoreCase(email.trim())) {
            return invalidResponse("Token does not match the provided email");
        }

        if (registrationToken.getExpirationDate().isBefore(LocalDateTime.now())) {
            return invalidResponse("Registration token has expired");
        }

        if (userRepository.existsByEmailIgnoreCase(registrationToken.getEmail())) {
            return invalidResponse("Email is already registered");
        }

        return ValidateTokenResponse.builder()
                .valid(true)
                .email(registrationToken.getEmail())
                .expirationDate(registrationToken.getExpirationDate())
                .message("Token is valid")
                .build();
    }

    public void validateTokenForRegistration(String token, String email) {
        ValidateTokenResponse response = validateToken(token, email);
        if (!response.isValid()) {
            throw new AuthException(response.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @Transactional
    public void consumeToken(String token) {
        RegistrationToken registrationToken = registrationTokenRepository.findByToken(token)
                .orElseThrow(() -> new AuthException("Invalid registration token", HttpStatus.BAD_REQUEST));
        registrationTokenRepository.delete(registrationToken);
    }

    private ValidateTokenResponse invalidResponse(String message) {
        return ValidateTokenResponse.builder()
                .valid(false)
                .message(message)
                .build();
    }

    private AuthUserPrincipal getCurrentPrincipal() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof AuthUserPrincipal)) {
            throw new AuthException("HR authentication required", HttpStatus.UNAUTHORIZED);
        }
        return (AuthUserPrincipal) principal;
    }
}
