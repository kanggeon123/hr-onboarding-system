package org.beaconfire.email;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.beaconfire.email.dto.EmailMessage;
import org.beaconfire.email.entity.EmailLog;
import org.beaconfire.email.repo.EmailLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.Set;

@Component
public class EmailListener {

    @Value("${spring.mail.username}")
    private String fromEmail;

    private final Validator validator;
    private final JavaMailSender mailSender;
    private final EmailLogRepository emailLogRepository;

    private static final Logger logger = LoggerFactory.getLogger(EmailListener.class);

    public EmailListener(Validator validator, JavaMailSender mailSender, EmailLogRepository emailLogRepository) {
        this.validator = validator;
        this.mailSender = mailSender;
        this.emailLogRepository = emailLogRepository;
    }

    @RabbitListener(queues = "${rabbitmq.queue}")
    public void onMessage(String json) {
        EmailMessage emailMessage = null;

        try {
            ObjectMapper mapper = new ObjectMapper();
            emailMessage = mapper.readValue(json, EmailMessage.class);

            Set<ConstraintViolation<EmailMessage>> violations = validator.validate(emailMessage);
            if (!violations.isEmpty()) {
                logger.error("Validation failed: {}", violations);
                saveLog("VALIDATION_ERROR", json, emailMessage.getTo(), emailMessage.getSubject(), violations.toString());
                return;
            }

            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setTo(emailMessage.getTo());
            mailMessage.setSubject(emailMessage.getSubject());
            mailMessage.setText(emailMessage.getBody());
            mailMessage.setFrom(fromEmail);

            mailSender.send(mailMessage);
            logger.info("Email sent to {}", emailMessage.getTo());
            saveLog("SUCCESS", json, emailMessage.getTo(), emailMessage.getSubject(), null);

        } catch (JsonProcessingException e) {
            logger.error("Failed to parse message: {}", json, e);
            saveLog("PARSE_ERROR", json, null, null, e.getMessage());
        } catch (Exception e) {
            logger.error("Failed to send email", e);
            saveLog("SEND_ERROR", json,
                    emailMessage != null ? emailMessage.getTo() : null,
                    emailMessage != null ? emailMessage.getSubject() : null,
                    e.getMessage());
        }
    }

    private void saveLog(String status, String json, String to, String subject, String errorMessage) {
        EmailLog log = new EmailLog();
        log.setStatus(status);
        log.setRawMessage(json);
        log.setTo(to);
        log.setSubject(subject);
        log.setErrorMessage(errorMessage);
        emailLogRepository.save(log);
    }
}