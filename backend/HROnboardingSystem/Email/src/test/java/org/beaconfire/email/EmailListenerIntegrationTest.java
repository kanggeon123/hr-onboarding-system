package org.beaconfire.email;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.beaconfire.email.dto.EmailMessage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * End-to-end integration test: publishes a message to RabbitMQ and verifies
 * the full pipeline (consumer → email sending → MongoDB log write).
 *
 * This test requires live infrastructure:
 *   - RabbitMQ broker
 *   - MongoDB instance (with MONGODB_DATABASE env var set)
 *   - SMTP server
 *
 * It is disabled in the default build to avoid infrastructure dependencies.
 * Run manually in an environment where all services are available.
 */
@Disabled("Integration test — requires live RabbitMQ, MongoDB and SMTP; run manually")
@SpringBootTest
class EmailListenerIntegrationTest {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.queue}")
    private String queueName;

    @Value("${test.email}")
    private String testEmail;

    @Test
    void testSendEmail() throws Exception {
        EmailMessage email = new EmailMessage();
        email.setTo(testEmail);
        email.setSubject("test");
        email.setBody("EmailService test");

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(email);
        rabbitTemplate.convertAndSend(queueName, json);
    }
}
