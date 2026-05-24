package org.beaconfire.email;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.beaconfire.email.dto.EmailMessage;
import org.beaconfire.email.entity.EmailLog;
import org.beaconfire.email.repo.EmailLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import javax.validation.Validation;
import javax.validation.Validator;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailListenerTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private EmailLogRepository emailLogRepository;

    @Spy
    private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @InjectMocks
    private EmailListener emailListener;

    private ObjectMapper mapper = new ObjectMapper();

    @Test
    void testSuccess() throws Exception {
        EmailMessage email = new EmailMessage();
        email.setTo("test@test.com");
        email.setSubject("hi");
        email.setBody("hello");
        String json = mapper.writeValueAsString(email);

        emailListener.onMessage(json);

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
        verify(emailLogRepository, times(1)).save(argThat(log ->
                "SUCCESS".equals(log.getStatus())
        ));
    }

    @Test
    void testParseError() {
        emailListener.onMessage("{invalid json}");

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
        verify(emailLogRepository, times(1)).save(argThat(log ->
                "PARSE_ERROR".equals(log.getStatus())
        ));
    }

    @Test
    void testValidationError() throws Exception {
        EmailMessage email = new EmailMessage();
        email.setTo("");
        email.setSubject("hi");
        email.setBody("hello");
        String json = mapper.writeValueAsString(email);

        emailListener.onMessage(json);

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
        verify(emailLogRepository, times(1)).save(argThat(log ->
                "VALIDATION_ERROR".equals(log.getStatus())
        ));
    }

    @Test
    void testSendError() throws Exception {
        EmailMessage email = new EmailMessage();
        email.setTo("test@test.com");
        email.setSubject("hi");
        email.setBody("hello");
        String json = mapper.writeValueAsString(email);

        doThrow(new MailSendException("SMTP error")).when(mailSender).send(any(SimpleMailMessage.class));

        emailListener.onMessage(json);

        verify(emailLogRepository, times(1)).save(argThat(log ->
                "SEND_ERROR".equals(log.getStatus())
        ));
    }
}