package com.beaconfire.hiring.service;

import com.beaconfire.hiring.config.HiringProperties;
import com.beaconfire.hiring.dto.GenerateTokenResponse;
import com.beaconfire.hiring.entity.RegistrationToken;
import com.beaconfire.hiring.repository.RegistrationTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RegistrationTokenServiceTest {

    @Mock
    private RegistrationTokenRepository tokenRepository;

    @Mock
    private EmailService emailService;

    private HiringProperties properties;
    private RegistrationTokenService service;

    @BeforeEach
    void setUp() {
        properties = new HiringProperties();
        properties.setRegistrationTokenHours(3);
        properties.setRegistrationUrl("http://localhost:5173/register");
        service = new RegistrationTokenService(tokenRepository, emailService, properties);
    }

    @Test
    void generateTokenAndSendEmail_savesActiveTokenAndSendsRegistrationLink() {
        String email = "new.hire@example.com";
        LocalDateTime before = LocalDateTime.now();

        GenerateTokenResponse response = service.generateTokenAndSendEmail(email);

        ArgumentCaptor<RegistrationToken> tokenCaptor = ArgumentCaptor.forClass(RegistrationToken.class);
        verify(tokenRepository).save(tokenCaptor.capture());
        RegistrationToken savedToken = tokenCaptor.getValue();

        assertThat(savedToken.getEmail()).isEqualTo(email);
        assertThat(savedToken.getToken()).isNotBlank();
        assertThat(savedToken.getActiveFlag()).isTrue();
        assertThat(savedToken.getCreatedAt()).isAfterOrEqualTo(before.minusSeconds(1));
        assertThat(Duration.between(savedToken.getCreatedAt(), savedToken.getExpirationDate()).toHours()).isEqualTo(3);

        assertThat(response.email()).isEqualTo(email);
        assertThat(response.token()).isEqualTo(savedToken.getToken());
        assertThat(response.registrationLink()).isEqualTo("http://localhost:5173/register?token=" + savedToken.getToken());
        assertThat(response.expiresAt()).isEqualTo(savedToken.getExpirationDate());

        verify(emailService).sendRegistrationEmail(email, response.registrationLink());
    }
}
