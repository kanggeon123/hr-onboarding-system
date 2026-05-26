package com.beaconfire.hiring.service;

import com.beaconfire.hiring.config.HiringProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    private HiringProperties properties;
    private EmailService service;

    @BeforeEach
    void setUp() {
        properties = new HiringProperties();
        properties.setHrEmailFrom("hr@beaconfire.local");
        service = new EmailService(mailSender, properties);
    }

    @Test
    void sendRegistrationEmail_whenEmailDisabled_logsOnlyAndDoesNotSend() {
        properties.setEmailEnabled(false);

        service.sendRegistrationEmail("new.hire@example.com", "http://localhost:5173/register?token=abc");

        verify(mailSender, never()).send(org.mockito.ArgumentMatchers.any(SimpleMailMessage.class));
    }

    @Test
    void sendRegistrationEmail_whenEmailEnabled_sendsExpectedMessage() {
        properties.setEmailEnabled(true);

        service.sendRegistrationEmail("new.hire@example.com", "http://localhost:5173/register?token=abc");

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage message = messageCaptor.getValue();

        assertThat(message.getFrom()).isEqualTo("hr@beaconfire.local");
        assertThat(message.getTo()).containsExactly("new.hire@example.com");
        assertThat(message.getSubject()).isEqualTo("Complete your onboarding registration");
        assertThat(message.getText()).contains("http://localhost:5173/register?token=abc");
    }

    @Test
    void sendApplicationDecisionEmail_whenEmailEnabled_sendsStatusAndComment() {
        properties.setEmailEnabled(true);

        service.sendApplicationDecisionEmail("employee@example.com", "REJECTED", "Missing document");

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage message = messageCaptor.getValue();

        assertThat(message.getFrom()).isEqualTo("hr@beaconfire.local");
        assertThat(message.getTo()).containsExactly("employee@example.com");
        assertThat(message.getSubject()).isEqualTo("Onboarding application decision");
        assertThat(message.getText()).contains("REJECTED").contains("Missing document");
    }
}
