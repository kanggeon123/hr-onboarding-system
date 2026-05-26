package com.beaconfire.hiring.service;

import com.beaconfire.hiring.config.HiringProperties;
import com.beaconfire.hiring.dto.EmailMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailRabbitMQService {
    private final RabbitTemplate rabbitTemplate;
    private final HiringProperties properties;
    private final ObjectMapper objectMapper;

    @Value("${rabbitmq.queue}")
    private String emailQueue;

    public EmailRabbitMQService(RabbitTemplate rabbitTemplate,
                        HiringProperties properties,
                        ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public void sendRegistrationEmail(String to, String registrationLink) {
        String subject = "Your Onboarding Registration Link";
        String body = "Dear New Hire,\n\n"
                + "Please complete your registration by clicking the link below.\n"
                + "This link is valid for " + properties.getRegistrationTokenHours() + " hour(s).\n\n"
                + registrationLink + "\n\n"
                + "If you did not expect this email, please disregard it.\n\n"
                + "Best regards,\nHR Team";
        publish(to, subject, body);
    }

    public void sendApprovalEmail(String to) {
        String subject = "Your Onboarding Application Has Been Approved";
        String body = "Dear Employee,\n\n"
                + "We are pleased to inform you that your onboarding application has been APPROVED.\n"
                + "Please log in to the HR portal for next steps.\n\n"
                + "Best regards,\nHR Team";
        publish(to, subject, body);
    }

    public void sendRejectionEmail(String to, String hrComment, String revisionUrl) {
        String subject = "Your Onboarding Application Has Been Rejected";
        String body = "Dear Employee,\n\n"
                + "We regret to inform you that your onboarding application has been REJECTED.\n\n"
                + "Reason / HR Comments:\n"
                + hrComment + "\n\n"
                + "Please address the feedback and resubmit your application using the link below:\n"
                + revisionUrl + "\n\n"
                + "Best regards,\nHR Team";
        publish(to, subject, body);
    }

    private void publish(String to, String subject, String body) {
        if (!properties.isEmailEnabled()) {
            return;
        }
        try {
            EmailMessage message = new EmailMessage(to, subject, body);
            String json = objectMapper.writeValueAsString(message);
            rabbitTemplate.convertAndSend(emailQueue, json);
        } catch (JsonProcessingException e) {
        }
    }
}
