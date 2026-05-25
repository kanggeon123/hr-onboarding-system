package com.beaconfire.hiring.service;

import com.beaconfire.hiring.config.HiringProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends transactional emails for HR Hiring workflows:
 * <ul>
 *   <li>Registration invitation (token link)</li>
 *   <li>Onboarding application approved</li>
 *   <li>Onboarding application rejected (with HR comment)</li>
 * </ul>
 *
 * When {@code hiring.email-enabled=false} the email is only logged so local
 * development works without a live SMTP connection.
 */
@Slf4j
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final HiringProperties properties;

    public EmailService(JavaMailSender mailSender, HiringProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    // -----------------------------------------------------------------------
    // Public API
    // -----------------------------------------------------------------------

    public void sendRegistrationEmail(String to, String registrationLink) {
        String subject = "Your Onboarding Registration Link";
        String body = "Dear New Hire,\n\n"
                + "Please complete your registration by clicking the link below.\n"
                + "This link is valid for " + properties.getRegistrationTokenHours() + " hour(s).\n\n"
                + registrationLink + "\n\n"
                + "If you did not expect this email, please disregard it.\n\n"
                + "Best regards,\nHR Team";
        send(to, subject, body);
    }

    public void sendApprovalEmail(String to) {
        String subject = "Your Onboarding Application Has Been Approved";
        String body = "Dear Employee,\n\n"
                + "We are pleased to inform you that your onboarding application has been APPROVED.\n"
                + "Please log in to the HR portal for next steps.\n\n"
                + "Best regards,\nHR Team";
        send(to, subject, body);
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
        send(to, subject, body);
    }

    // -----------------------------------------------------------------------
    // Internal helpers
    // -----------------------------------------------------------------------

    private void send(String to, String subject, String body) {
        if (!properties.isEmailEnabled()) {
            log.info("[EMAIL SKIPPED – email-enabled=false] To={} | Subject={}", to, subject);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(properties.getHrEmailFrom());
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("[EMAIL SENT] To={} | Subject={}", to, subject);
        } catch (Exception ex) {
            log.error("[EMAIL ERROR] Failed to send email to {}: {}", to, ex.getMessage(), ex);
        }
    }
}
