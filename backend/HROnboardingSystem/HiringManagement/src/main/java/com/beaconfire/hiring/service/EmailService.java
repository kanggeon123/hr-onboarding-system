package com.beaconfire.hiring.service;

import com.beaconfire.hiring.config.HiringProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final HiringProperties properties;

    public EmailService(JavaMailSender mailSender, HiringProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    public void sendRegistrationEmail(String to, String link) {
        String subject = "Complete your onboarding registration";
        String body = "Please complete your onboarding registration using this link:\n\n" + link;
        sendOrLog(to, subject, body);
    }

    public void sendApplicationDecisionEmail(String to, String status, String comment) {
        String subject = "Onboarding application decision";
        String body = "Your onboarding application status is: " + status + "\n\nComment:\n" + (comment == null ? "" : comment);
        sendOrLog(to, subject, body);
    }

    private void sendOrLog(String to, String subject, String body) {
        if (!properties.isEmailEnabled()) {
            log.info("EMAIL DISABLED to={} subject='{}' body='{}'", to, subject, body);
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(properties.getHrEmailFrom());
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
        log.info("EMAIL SENT to={} subject='{}'", to, subject);
    }
}
