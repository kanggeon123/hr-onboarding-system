package com.beaconfire.hiring.service;

import com.beaconfire.hiring.config.HiringProperties;
import com.beaconfire.hiring.dto.EmailMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailRabbitMQServiceTest {

    private static final String EMAIL_QUEUE = "test.email.queue";
    private static final String TO = "employee@example.com";
    private static final String STUB_JSON = "{\"to\":\"employee@example.com\",\"subject\":\"stub\",\"body\":\"stub\"}";

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private ObjectMapper objectMapper;

    private HiringProperties properties;
    private EmailRabbitMQService service;

    @BeforeEach
    void setUp() {
        properties = new HiringProperties();
        properties.setRegistrationTokenHours(24);
        service = new EmailRabbitMQService(rabbitTemplate, properties, objectMapper);

        ReflectionTestUtils.setField(service, "emailQueue", EMAIL_QUEUE);
    }

    @Test
    void sendRegistrationEmailTest() throws Exception {
        properties.setEmailEnabled(true);
        String link = "http://localhost:5173/register?token=abc123";
        when(objectMapper.writeValueAsString(any(EmailMessage.class))).thenReturn(STUB_JSON);

        service.sendRegistrationEmail(TO, link);

        ArgumentCaptor<EmailMessage> captor = ArgumentCaptor.forClass(EmailMessage.class);
        verify(objectMapper).writeValueAsString(captor.capture());
        EmailMessage msg = captor.getValue();

        assertThat(msg.getTo()).isEqualTo(TO);
        assertThat(msg.getSubject()).isEqualTo("Your Onboarding Registration Link");
        // body should contain the registration link
        assertThat(msg.getBody()).contains(link);
        // body should contain the token validity hours sourced from properties
        assertThat(msg.getBody()).contains("24");

        // the serialized JSON must be forwarded to the correct queue
        verify(rabbitTemplate).convertAndSend(EMAIL_QUEUE, STUB_JSON);
    }

    @Test
    void sendApprovalEmailTest() throws Exception {
        properties.setEmailEnabled(true);
        when(objectMapper.writeValueAsString(any(EmailMessage.class))).thenReturn(STUB_JSON);

        service.sendApprovalEmail(TO);

        ArgumentCaptor<EmailMessage> captor = ArgumentCaptor.forClass(EmailMessage.class);
        verify(objectMapper).writeValueAsString(captor.capture());
        EmailMessage msg = captor.getValue();

        assertThat(msg.getTo()).isEqualTo(TO);
        assertThat(msg.getSubject()).isEqualTo("Your Onboarding Application Has Been Approved");
        // body must explicitly mention APPROVED
        assertThat(msg.getBody()).containsIgnoringCase("APPROVED");

        verify(rabbitTemplate).convertAndSend(EMAIL_QUEUE, STUB_JSON);
    }

    @Test
    void sendRejectionEmailTest() throws Exception {
        properties.setEmailEnabled(true);
        String hrComment = "Missing passport copy";
        String revisionUrl = "http://localhost:5173/revise?id=42";
        when(objectMapper.writeValueAsString(any(EmailMessage.class))).thenReturn(STUB_JSON);

        service.sendRejectionEmail(TO, hrComment, revisionUrl);

        ArgumentCaptor<EmailMessage> captor = ArgumentCaptor.forClass(EmailMessage.class);
        verify(objectMapper).writeValueAsString(captor.capture());
        EmailMessage msg = captor.getValue();

        assertThat(msg.getTo()).isEqualTo(TO);
        assertThat(msg.getSubject()).isEqualTo("Your Onboarding Application Has Been Rejected");
        // body must contain the HR comment and the revision URL
        assertThat(msg.getBody()).contains(hrComment);
        assertThat(msg.getBody()).contains(revisionUrl);
        // body must explicitly mention REJECTED
        assertThat(msg.getBody()).containsIgnoringCase("REJECTED");

        verify(rabbitTemplate).convertAndSend(EMAIL_QUEUE, STUB_JSON);
    }
}
