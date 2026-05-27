package com.beaconfire.hiring.dto;

import com.beaconfire.hiring.enums.ApplicationStatus;
import com.beaconfire.hiring.enums.ApplicationType;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class HiringDtoTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    // -----------------------------------------------------------------------
    // EmailMessage — getter / setter
    // -----------------------------------------------------------------------

    @Test
    void emailMessage_gettersAndSetters() {
        EmailMessage msg = new EmailMessage();
        msg.setTo("employee@example.com");
        msg.setSubject("Test Subject");
        msg.setBody("Test body content");

        assertThat(msg.getTo()).isEqualTo("employee@example.com");
        assertThat(msg.getSubject()).isEqualTo("Test Subject");
        assertThat(msg.getBody()).isEqualTo("Test body content");
    }

    @Test
    void emailMessage_allArgsConstructor() {
        EmailMessage msg = new EmailMessage(
                "to@example.com", "Subject", "Body");

        assertThat(msg.getTo()).isEqualTo("to@example.com");
        assertThat(msg.getSubject()).isEqualTo("Subject");
        assertThat(msg.getBody()).isEqualTo("Body");
    }

    @Test
    void emailMessage_equalsAndHashCode() {
        EmailMessage m1 = new EmailMessage("a@b.com", "S", "B");
        EmailMessage m2 = new EmailMessage("a@b.com", "S", "B");

        assertThat(m1).isEqualTo(m2);
        assertThat(m1.hashCode()).isEqualTo(m2.hashCode());
    }

    // -----------------------------------------------------------------------
    // DecisionResponse — record
    // -----------------------------------------------------------------------

    @Test
    void decisionResponse_fieldsAccessible() {
        DecisionResponse resp = new DecisionResponse(
                "42", ApplicationStatus.APPROVED, "Application approved successfully.");

        assertThat(resp.applicationId()).isEqualTo("42");
        assertThat(resp.status()).isEqualTo(ApplicationStatus.APPROVED);
        assertThat(resp.message()).isEqualTo("Application approved successfully.");
    }

    @Test
    void decisionResponse_rejected_fieldsAccessible() {
        DecisionResponse resp = new DecisionResponse(
                "7", ApplicationStatus.REJECTED, "Application rejected. Reason: Missing docs.");

        assertThat(resp.applicationId()).isEqualTo("7");
        assertThat(resp.status()).isEqualTo(ApplicationStatus.REJECTED);
        assertThat(resp.message()).contains("Missing docs.");
    }

    // -----------------------------------------------------------------------
    // ApplicationSummaryResponse — record
    // -----------------------------------------------------------------------

    @Test
    void applicationSummaryResponse_allFields() {
        LocalDateTime modDate = LocalDateTime.of(2026, 5, 24, 10, 0);

        ApplicationSummaryResponse summary = new ApplicationSummaryResponse(
                "1", "Amy Chen", "amy@example.com",
                ApplicationType.ONBOARDING, ApplicationStatus.PENDING, modDate);

        assertThat(summary.id()).isEqualTo("1");
        assertThat(summary.legalFullName()).isEqualTo("Amy Chen");
        assertThat(summary.email()).isEqualTo("amy@example.com");
        assertThat(summary.applicationType()).isEqualTo(ApplicationType.ONBOARDING);
        assertThat(summary.status()).isEqualTo(ApplicationStatus.PENDING);
        assertThat(summary.lastModificationDate()).isEqualTo(modDate);
    }

    // -----------------------------------------------------------------------
    // GenerateTokenRequest — Bean Validation
    // -----------------------------------------------------------------------

    @Test
    void generateTokenRequest_validEmail_noViolations() {
        GenerateTokenRequest req = new GenerateTokenRequest("valid@example.com");

        Set<ConstraintViolation<GenerateTokenRequest>> violations =
                validator.validate(req);

        assertThat(violations).isEmpty();
    }

    @Test
    void generateTokenRequest_blankEmail_hasViolations() {
        GenerateTokenRequest req = new GenerateTokenRequest("");

        Set<ConstraintViolation<GenerateTokenRequest>> violations =
                validator.validate(req);

        assertThat(violations).isNotEmpty();
    }

    @Test
    void generateTokenRequest_invalidEmailFormat_hasViolations() {
        GenerateTokenRequest req = new GenerateTokenRequest("not-an-email");

        Set<ConstraintViolation<GenerateTokenRequest>> violations =
                validator.validate(req);

        assertThat(violations).isNotEmpty();
    }

    // -----------------------------------------------------------------------
    // GenerateTokenResponse — record
    // -----------------------------------------------------------------------

    @Test
    void generateTokenResponse_allFields() {
        LocalDateTime expiry = LocalDateTime.of(2026, 5, 27, 3, 0);
        GenerateTokenResponse resp = new GenerateTokenResponse(
                "hire@example.com",
                "token-xyz",
                "http://localhost:5173/register?token=token-xyz",
                expiry);

        assertThat(resp.email()).isEqualTo("hire@example.com");
        assertThat(resp.token()).isEqualTo("token-xyz");
        assertThat(resp.registrationLink())
                .isEqualTo("http://localhost:5173/register?token=token-xyz");
        assertThat(resp.expiresAt()).isEqualTo(expiry);
    }

    // -----------------------------------------------------------------------
    // CommentRequest — Bean Validation
    // -----------------------------------------------------------------------

    @Test
    void commentRequest_validComment_noViolations() {
        CommentRequest req = new CommentRequest("This is a valid comment.");

        Set<ConstraintViolation<CommentRequest>> violations = validator.validate(req);

        assertThat(violations).isEmpty();
    }

    @Test
    void commentRequest_blankComment_hasViolations() {
        CommentRequest req = new CommentRequest("");

        Set<ConstraintViolation<CommentRequest>> violations = validator.validate(req);

        assertThat(violations).isNotEmpty();
    }

    @Test
    void commentRequest_tooLong_hasViolations() {
        // @Size(max = 2000) — create a string of 2001 chars
        String tooLong = "a".repeat(2001);
        CommentRequest req = new CommentRequest(tooLong);

        Set<ConstraintViolation<CommentRequest>> violations = validator.validate(req);

        assertThat(violations).isNotEmpty();
    }

    // -----------------------------------------------------------------------
    // RejectApplicationRequest — Bean Validation
    // -----------------------------------------------------------------------

    @Test
    void rejectApplicationRequest_validComment_noViolations() {
        RejectApplicationRequest req = new RejectApplicationRequest("Missing passport copy.");

        Set<ConstraintViolation<RejectApplicationRequest>> violations =
                validator.validate(req);

        assertThat(violations).isEmpty();
    }

    @Test
    void rejectApplicationRequest_blankComment_hasViolations() {
        RejectApplicationRequest req = new RejectApplicationRequest("   ");

        Set<ConstraintViolation<RejectApplicationRequest>> violations =
                validator.validate(req);

        assertThat(violations).isNotEmpty();
    }

    // -----------------------------------------------------------------------
    // ApplicationDetailResponse — record
    // -----------------------------------------------------------------------

    @Test
    void applicationDetailResponse_allFields() {
        LocalDateTime now = LocalDateTime.of(2026, 5, 27, 10, 0);

        ApplicationDocumentResponse docResp = new ApplicationDocumentResponse(
                "doc-1", "Passport", "docs/passport.pdf", false, "Needs renewal", now);

        ApplicationDetailResponse detail = new ApplicationDetailResponse(
                "1",
                101L,
                "Charles Liu",
                "Charles",
                "Liu",
                null,
                "Charlie",
                "charles@example.com",
                "3237818787",
                null,
                "6789",
                LocalDate.of(1996, 2, 1),
                "Male",
                "H1-B",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                "1 Main St, San Jose, CA 95112",
                ApplicationStatus.PENDING,
                ApplicationType.ONBOARDING,
                "Awaiting review",
                now,
                now,
                List.of(docResp));

        assertThat(detail.id()).isEqualTo("1");
        assertThat(detail.userId()).isEqualTo(101L);
        assertThat(detail.legalFullName()).isEqualTo("Charles Liu");
        assertThat(detail.firstName()).isEqualTo("Charles");
        assertThat(detail.lastName()).isEqualTo("Liu");
        assertThat(detail.middleName()).isNull();
        assertThat(detail.preferredName()).isEqualTo("Charlie");
        assertThat(detail.email()).isEqualTo("charles@example.com");
        assertThat(detail.ssnLastFour()).isEqualTo("6789");
        assertThat(detail.status()).isEqualTo(ApplicationStatus.PENDING);
        assertThat(detail.applicationType()).isEqualTo(ApplicationType.ONBOARDING);
        assertThat(detail.documents()).hasSize(1);
        assertThat(detail.documents().get(0).id()).isEqualTo("doc-1");
    }

    // -----------------------------------------------------------------------
    // ApplicationDocumentResponse — record
    // -----------------------------------------------------------------------

    @Test
    void applicationDocumentResponse_allFields() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 5, 20, 10, 30);

        ApplicationDocumentResponse resp = new ApplicationDocumentResponse(
                "doc-1", "I-20", "docs/i20.pdf", true, "Expired", createdAt);

        assertThat(resp.id()).isEqualTo("doc-1");
        assertThat(resp.title()).isEqualTo("I-20");
        assertThat(resp.path()).isEqualTo("docs/i20.pdf");
        assertThat(resp.required()).isTrue();
        assertThat(resp.hrComment()).isEqualTo("Expired");
        assertThat(resp.createdAt()).isEqualTo(createdAt);
    }

    @Test
    void applicationDocumentResponse_nullComment_isAllowed() {
        ApplicationDocumentResponse resp = new ApplicationDocumentResponse(
                "doc-2", "Driver License", "docs/dl.pdf", false, null,
                LocalDateTime.now());

        assertThat(resp.hrComment()).isNull();
        assertThat(resp.required()).isFalse();
    }

    // -----------------------------------------------------------------------
    // Enums — ApplicationStatus / ApplicationType
    // -----------------------------------------------------------------------

    @Test
    void applicationStatus_allThreeValuesExist() {
        assertThat(com.beaconfire.hiring.enums.ApplicationStatus.valueOf("PENDING"))
                .isEqualTo(com.beaconfire.hiring.enums.ApplicationStatus.PENDING);
        assertThat(com.beaconfire.hiring.enums.ApplicationStatus.valueOf("APPROVED"))
                .isEqualTo(com.beaconfire.hiring.enums.ApplicationStatus.APPROVED);
        assertThat(com.beaconfire.hiring.enums.ApplicationStatus.valueOf("REJECTED"))
                .isEqualTo(com.beaconfire.hiring.enums.ApplicationStatus.REJECTED);
    }

    @Test
    void applicationType_bothValuesExist() {
        assertThat(ApplicationType.valueOf("ONBOARDING")).isEqualTo(ApplicationType.ONBOARDING);
        assertThat(ApplicationType.valueOf("STEM_OPT")).isEqualTo(ApplicationType.STEM_OPT);
    }
}
