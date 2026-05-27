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
    // private final EmailService emailService;
    private final EmailRabbitMQService emailRabbitMQService;
    private final HiringProperties properties;

    public RegistrationTokenService(RegistrationTokenRepository tokenRepository,
                                    // EmailService emailService,
                                    EmailRabbitMQService emailRabbitMQService,
                                    HiringProperties properties) {
        this.tokenRepository = tokenRepository;
        this.emailRabbitMQService = emailRabbitMQService;
        // this.emailService = emailService;
        this.properties = properties;
    }

    public GenerateTokenResponse generateTokenAndSendEmail(String email, Integer userId) {
        String tokenValue = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(properties.getRegistrationTokenHours());

        // System.out.println(userId);

        RegistrationToken token = RegistrationToken.builder()
                .token(tokenValue)
                .email(email)
                .expirationDate(expiresAt)
                .createBy(userId)
                .build();
        tokenRepository.save(token);

        String link = properties.getRegistrationUrl() + "?token=" + tokenValue;
        emailRabbitMQService.sendRegistrationEmail(email, link);
        return new GenerateTokenResponse(email, tokenValue, link, expiresAt);
    }
}
