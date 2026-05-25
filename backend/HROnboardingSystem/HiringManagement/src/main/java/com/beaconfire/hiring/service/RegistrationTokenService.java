package com.beaconfire.hiring.service;

import com.beaconfire.hiring.config.HiringProperties;
import com.beaconfire.hiring.dto.GenerateTokenResponse;
import com.beaconfire.hiring.entity.RegistrationToken;
import com.beaconfire.hiring.repository.RegistrationTokenRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class RegistrationTokenService {
    private final RegistrationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final HiringProperties properties;

    public RegistrationTokenService(RegistrationTokenRepository tokenRepository,
                                    EmailService emailService,
                                    HiringProperties properties) {
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.properties = properties;
    }

    /**
     * Generates a registration token for {@code email}, persists it, and sends the invitation email.
     *
     * @param email     the new hire's email address
     * @param hrUserId  the ID of the HR user creating this token (FK → User.ID)
     */
    public GenerateTokenResponse generateTokenAndSendEmail(String email, Integer hrUserId) {
        String tokenValue = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(properties.getRegistrationTokenHours());

        System.out.println(tokenValue);

        RegistrationToken token = RegistrationToken.builder()
                .token(tokenValue)
                .email(email)
                .expirationDate(expiresAt)
                .createBy(hrUserId)
                .build();
        tokenRepository.save(token);

        String link = properties.getRegistrationUrl() + "?token=" + tokenValue;
        emailService.sendRegistrationEmail(email, link);
        return new GenerateTokenResponse(email, tokenValue, link, expiresAt);
    }
}
