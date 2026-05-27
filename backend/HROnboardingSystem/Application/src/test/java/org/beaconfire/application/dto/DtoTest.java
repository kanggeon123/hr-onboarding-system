package org.beaconfire.application.dto;

import org.junit.jupiter.api.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DtoTest {

    // -----------------------------------------------------------------------
    // ApiResponse
    // -----------------------------------------------------------------------

    @Test
    void apiResponse_constructorSetsFields() {
        ApiResponse<String> response = new ApiResponse<>("Success", "payload");

        assertThat(response.getMessage()).isEqualTo("Success");
        assertThat(response.getData()).isEqualTo("payload");
    }

    @Test
    void apiResponse_nullData_isAllowed() {
        ApiResponse<Void> response = new ApiResponse<>("Not Found", null);

        assertThat(response.getMessage()).isEqualTo("Not Found");
        assertThat(response.getData()).isNull();
    }

    @Test
    void apiResponse_genericWithMapData() {
        java.util.Map<String, String> data = new java.util.HashMap<>();
        data.put("employeeId", "EMP-001");

        ApiResponse<java.util.Map<String, String>> response = new ApiResponse<>("created", data);

        assertThat(response.getData().get("employeeId")).isEqualTo("EMP-001");
    }

    // -----------------------------------------------------------------------
    // ApplicationTrackingDto
    // -----------------------------------------------------------------------

    @Test
    void applicationTrackingDto_builderSetsAllFields() {
        LocalDateTime modTime = LocalDateTime.of(2026, 1, 15, 10, 0);

        ApplicationTrackingDto dto = ApplicationTrackingDto.builder()
                .id(1)
                .name("John Doe")
                .applicationType("OPT")
                .status("PENDING_I20")
                .lastModificationDate(modTime)
                .build();

        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getName()).isEqualTo("John Doe");
        assertThat(dto.getApplicationType()).isEqualTo("OPT");
        assertThat(dto.getStatus()).isEqualTo("PENDING_I20");
        assertThat(dto.getLastModificationDate()).isEqualTo(modTime);
    }

    @Test
    void applicationTrackingDto_equalsAndHashCode() {
        ApplicationTrackingDto d1 = ApplicationTrackingDto.builder()
                .id(1).name("John Doe").applicationType("OPT").status("PENDING_I20").build();
        ApplicationTrackingDto d2 = ApplicationTrackingDto.builder()
                .id(1).name("John Doe").applicationType("OPT").status("PENDING_I20").build();

        assertThat(d1).isEqualTo(d2);
        assertThat(d1.hashCode()).isEqualTo(d2.hashCode());
    }

    @Test
    void applicationTrackingDto_setterOverridesBuilder() {
        ApplicationTrackingDto dto = ApplicationTrackingDto.builder()
                .status("PENDING_I20").build();
        dto.setStatus("APPROVED");

        assertThat(dto.getStatus()).isEqualTo("APPROVED");
    }

    // -----------------------------------------------------------------------
    // ApplicationWorkFlowResult
    // -----------------------------------------------------------------------

    @Test
    void applicationWorkFlowResult_allArgsConstructor() {
        LocalDateTime create = LocalDateTime.of(2025, 6, 1, 9, 0);
        LocalDateTime modify = LocalDateTime.of(2025, 6, 2, 9, 0);

        ApplicationWorkFlowResult result = new ApplicationWorkFlowResult(
                "EMP-001", "PENDING", "Onboarding", "All good", create, modify);

        assertThat(result.getEmployeeID()).isEqualTo("EMP-001");
        assertThat(result.getStatus()).isEqualTo("PENDING");
        assertThat(result.getApplicationType()).isEqualTo("Onboarding");
        assertThat(result.getComment()).isEqualTo("All good");
        assertThat(result.getCreateDate()).isEqualTo(create);
        assertThat(result.getLastModificationDate()).isEqualTo(modify);
    }

    @Test
    void applicationWorkFlowResult_setterUpdatesField() {
        ApplicationWorkFlowResult result = new ApplicationWorkFlowResult(
                "EMP-001", "PENDING", "Onboarding", null, null, null);
        result.setStatus("APPROVED");
        result.setComment("HR approved");

        assertThat(result.getStatus()).isEqualTo("APPROVED");
        assertThat(result.getComment()).isEqualTo("HR approved");
    }

    // -----------------------------------------------------------------------
    // DigitalDocumentResult
    // -----------------------------------------------------------------------

    @Test
    void digitalDocumentResult_allArgsConstructor() {
        DigitalDocumentResult result = new DigitalDocumentResult(
                "W4", true, "/forms/w4.pdf", "W4 tax form", "W4 Form");

        assertThat(result.getType()).isEqualTo("W4");
        assertThat(result.getIsRequired()).isTrue();
        assertThat(result.getPath()).isEqualTo("/forms/w4.pdf");
        assertThat(result.getDescription()).isEqualTo("W4 tax form");
        assertThat(result.getTitle()).isEqualTo("W4 Form");
    }

    @Test
    void digitalDocumentResult_notRequired() {
        DigitalDocumentResult result = new DigitalDocumentResult(
                "I9", false, "/forms/i9.pdf", null, "I9 Form");

        assertThat(result.getIsRequired()).isFalse();
        assertThat(result.getDescription()).isNull();
    }

    // -----------------------------------------------------------------------
    // DocumentDto
    // -----------------------------------------------------------------------

    @Test
    void documentDto_builderSetsAllFields() {
        LocalDate date = LocalDate.of(2026, 3, 1);

        DocumentDto dto = DocumentDto.builder()
                .id("DOC-1")
                .path("/docs/receipt.pdf")
                .title("OPT Receipt")
                .comment("Submitted")
                .createDate(date)
                .build();

        assertThat(dto.getId()).isEqualTo("DOC-1");
        assertThat(dto.getPath()).isEqualTo("/docs/receipt.pdf");
        assertThat(dto.getTitle()).isEqualTo("OPT Receipt");
        assertThat(dto.getComment()).isEqualTo("Submitted");
        assertThat(dto.getCreateDate()).isEqualTo(date);
    }

    @Test
    void documentDto_partialBuilder_nullFields() {
        DocumentDto dto = DocumentDto.builder()
                .path("/docs/ead.pdf")
                .title("EAD")
                .build();

        assertThat(dto.getId()).isNull();
        assertThat(dto.getComment()).isNull();
        assertThat(dto.getCreateDate()).isNull();
    }

    // -----------------------------------------------------------------------
    // PersonalDocumentResult
    // -----------------------------------------------------------------------

    @Test
    void personalDocumentResult_allArgsConstructor() {
        Date now = new Date();
        PersonalDocumentResult result = new PersonalDocumentResult("I20 Document", "/docs/i20.pdf", now);

        assertThat(result.getTitle()).isEqualTo("I20 Document");
        assertThat(result.getPath()).isEqualTo("/docs/i20.pdf");
        assertThat(result.getCreateDate()).isEqualTo(now);
    }

    @Test
    void personalDocumentResult_nullCreateDate() {
        PersonalDocumentResult result = new PersonalDocumentResult("EAD", "/docs/ead.pdf", null);

        assertThat(result.getCreateDate()).isNull();
    }

    // -----------------------------------------------------------------------
    // VisaStatusDto
    // -----------------------------------------------------------------------

    @Test
    void visaStatusDto_builderSetsAllFields() {
        LocalDate expDate = LocalDate.of(2028, 5, 1);
        DocumentDto doc = DocumentDto.builder().title("I20").path("/docs/i20.pdf").build();

        VisaStatusDto dto = VisaStatusDto.builder()
                .employeeId("EMP-001")
                .name("John Doe")
                .workAuthorization("OPT")
                .expirationDate(expDate)
                .daysLeft(730L)
                .documents(Arrays.asList(doc))
                .applicationId(10)
                .applicationStatus("PENDING_EAD")
                .action("REJECT")
                .build();

        assertThat(dto.getEmployeeId()).isEqualTo("EMP-001");
        assertThat(dto.getName()).isEqualTo("John Doe");
        assertThat(dto.getWorkAuthorization()).isEqualTo("OPT");
        assertThat(dto.getExpirationDate()).isEqualTo(expDate);
        assertThat(dto.getDaysLeft()).isEqualTo(730L);
        assertThat(dto.getDocuments()).hasSize(1);
        assertThat(dto.getDocuments().get(0).getTitle()).isEqualTo("I20");
        assertThat(dto.getApplicationId()).isEqualTo(10);
        assertThat(dto.getApplicationStatus()).isEqualTo("PENDING_EAD");
        assertThat(dto.getAction()).isEqualTo("REJECT");
    }

    @Test
    void visaStatusDto_nullDocuments() {
        VisaStatusDto dto = VisaStatusDto.builder()
                .employeeId("EMP-002")
                .documents(null)
                .build();

        assertThat(dto.getDocuments()).isNull();
    }

    // -----------------------------------------------------------------------
    // EmailMessage — @NotBlank validation
    // -----------------------------------------------------------------------

    @Test
    void emailMessage_settersAndGetters() {
        EmailMessage msg = new EmailMessage();
        msg.setTo("hr@example.com");
        msg.setSubject("OPT Status Update");
        msg.setBody("Your document has been received.");

        assertThat(msg.getTo()).isEqualTo("hr@example.com");
        assertThat(msg.getSubject()).isEqualTo("OPT Status Update");
        assertThat(msg.getBody()).isEqualTo("Your document has been received.");
    }

    @Test
    void emailMessage_validMessage_noViolations() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

        EmailMessage msg = new EmailMessage();
        msg.setTo("hr@example.com");
        msg.setSubject("Status Update");
        msg.setBody("Please check your portal.");

        Set<ConstraintViolation<EmailMessage>> violations = validator.validate(msg);

        assertThat(violations).isEmpty();
    }

    @Test
    void emailMessage_blankTo_producesViolation() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

        EmailMessage msg = new EmailMessage();
        msg.setTo("");
        msg.setSubject("Subject");
        msg.setBody("Body");

        Set<ConstraintViolation<EmailMessage>> violations = validator.validate(msg);

        assertThat(violations).isNotEmpty();
        assertThat(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("to")))
                .isTrue();
    }

    @Test
    void emailMessage_blankSubjectAndBody_produceTwoViolations() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

        EmailMessage msg = new EmailMessage();
        msg.setTo("hr@example.com");
        msg.setSubject("   ");
        msg.setBody("   ");

        Set<ConstraintViolation<EmailMessage>> violations = validator.validate(msg);

        assertThat(violations).hasSize(2);
    }
}
