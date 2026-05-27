package com.beaconfire.hiring.service;

import com.beaconfire.hiring.document.AddressDoc;
import com.beaconfire.hiring.document.Employee;
import com.beaconfire.hiring.document.PersonalDocumentDoc;
import com.beaconfire.hiring.document.VisaStatusDoc;
import com.beaconfire.hiring.dto.ApplicationDetailResponse;
import com.beaconfire.hiring.dto.ApplicationDocumentResponse;
import com.beaconfire.hiring.dto.ApplicationSummaryResponse;
import com.beaconfire.hiring.entity.ApplicationWorkFlow;
import com.beaconfire.hiring.enums.ApplicationStatus;
import com.beaconfire.hiring.enums.ApplicationType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationMapperTest {

    private final ApplicationMapper mapper = new ApplicationMapper();

    // -----------------------------------------------------------------------
    // toSummary
    // -----------------------------------------------------------------------

    @Test
    void toSummary_mapsEffectiveValues() {
        // given: ApplicationWorkFlow
        ApplicationWorkFlow workflow = new ApplicationWorkFlow();
        workflow.setId(42);
        LocalDateTime modified = LocalDateTime.of(2026, 5, 24, 13, 0);
        workflow.setLastModificationDate(modified);
        workflow.setApplicationType("STEM_OPT");
        workflow.setStatus("PENDING");

        // given: Employee
        Employee emp = Employee.builder()
                .firstName("Charles")
                .lastName("Liu")
                .email("charles@example.com")
                .build();

        // when
        ApplicationSummaryResponse summary = mapper.toSummary(workflow, emp);

        // then
        // id comes from ApplicationWorkFlow.id (Integer -> String)
        assertThat(summary.id()).isEqualTo("42");
        assertThat(summary.legalFullName()).isEqualTo("Charles Liu");
        assertThat(summary.email()).isEqualTo("charles@example.com");
        assertThat(summary.applicationType()).isEqualTo(ApplicationType.STEM_OPT);
        assertThat(summary.status()).isEqualTo(ApplicationStatus.PENDING);
        assertThat(summary.lastModificationDate()).isEqualTo(modified);
    }

    // -----------------------------------------------------------------------
    // toDetail
    // -----------------------------------------------------------------------

    @Test
    void toDetail_mapsFormFieldsDocumentsAndMaskedSsn() {
        // given: ApplicationWorkFlow
        ApplicationWorkFlow workflow = new ApplicationWorkFlow();
        workflow.setId(1);
        LocalDateTime created  = LocalDateTime.of(2026, 5, 20, 0, 0);
        LocalDateTime modified = LocalDateTime.of(2026, 5, 24, 13, 0);
        workflow.setCreateDate(created);
        workflow.setLastModificationDate(modified);
        workflow.setStatus("PENDING_REVIEW");
        workflow.setApplicationType("STEM_OPT");
        workflow.setComment("Looks good");

        // given: active VisaStatusDoc
        VisaStatusDoc visa = new VisaStatusDoc();
        visa.setVisaType("H1-B");
        visa.setActiveFlag(true);
        visa.setStartDate(toDate(LocalDate.of(2026, 1, 1)));
        visa.setEndDate(toDate(LocalDate.of(2027, 1, 1)));

        // given: AddressDoc
        AddressDoc address = new AddressDoc();
        address.setAddressLine1("1 Main St");
        address.setAddressLine2("Apt 2");
        address.setCity("San Jose");
        address.setState("CA");
        address.setZipCode("95112");

        // given: PersonalDocumentDoc
        LocalDateTime documentDate = LocalDateTime.of(2026, 5, 24, 10, 30);
        PersonalDocumentDoc doc = new PersonalDocumentDoc();
        doc.setId("doc-1");
        doc.setTitle("Driver License");
        doc.setPath("personal-documents/driver-license.png");
        doc.setComment("Clear image");
        doc.setCreateDate(toDate(documentDate));

        // given: Employee
        Employee emp = Employee.builder()
                .id("emp-1")
                .userId("101")
                .firstName("Charles")
                .lastName("Liu")
                .email("charles@example.com")
                .ssn("123-45-6789")
                .dob(toDate(LocalDate.of(1996, 2, 1)))
                .gender("Male")
                .cellPhone("3237818787")
                .alternatePhone("5550001111")
                .visaStatus(List.of(visa))
                .address(List.of(address))
                .personalDocument(List.of(doc))
                .build();

        // when
        ApplicationDetailResponse detail = mapper.toDetail(workflow, emp);

        // then: basic fields
        // id comes from ApplicationWorkFlow.id (Integer -> String)
        assertThat(detail.id()).isEqualTo("1");
        assertThat(detail.legalFullName()).isEqualTo("Charles Liu");

        // SSN: only last 4 digits are exposed
        assertThat(detail.ssnLastFour()).isEqualTo("6789");

        // visa (active entry)
        assertThat(detail.workAuthorization()).isEqualTo("H1-B");
        assertThat(detail.authorizationStartDate()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(detail.authorizationEndDate()).isEqualTo(LocalDate.of(2027, 1, 1));

        // address: formatAddress joins fields with ", " (space before zipCode only)
        assertThat(detail.currentAddress()).isEqualTo("1 Main St, Apt 2, San Jose, CA 95112");

        // HR comment comes from ApplicationWorkFlow.comment
        assertThat(detail.hrComment()).isEqualTo("Looks good");

        // documents
        assertThat(detail.documents()).hasSize(1);
        ApplicationDocumentResponse docResp = detail.documents().get(0);
        assertThat(docResp.id()).isEqualTo("doc-1");
        assertThat(docResp.title()).isEqualTo("Driver License");
        assertThat(docResp.path()).isEqualTo("personal-documents/driver-license.png");
        // PersonalDocumentDoc has no 'required' field; mapper always sets it to false
        assertThat(docResp.required()).isFalse();
        // PersonalDocumentDoc.comment maps to hrComment in the DTO
        assertThat(docResp.hrComment()).isEqualTo("Clear image");
        assertThat(docResp.createdAt()).isEqualTo(documentDate);
    }

    // -----------------------------------------------------------------------
    // Helpers: LocalDate / LocalDateTime -> java.util.Date
    // -----------------------------------------------------------------------

    private Date toDate(LocalDate localDate) {
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private Date toDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
}
