// package com.beaconfire.hiring.service;
//
// import com.beaconfire.hiring.dto.ApplicationDetailResponse;
// import com.beaconfire.hiring.dto.ApplicationDocumentResponse;
// import com.beaconfire.hiring.dto.ApplicationSummaryResponse;
// // import com.beaconfire.hiring.entity.ApplicationDocument;
// import com.beaconfire.hiring.document.Employee;
// import com.beaconfire.hiring.enums.ApplicationStatus;
// import com.beaconfire.hiring.enums.ApplicationType;
// import org.junit.jupiter.api.Test;
//
// import java.time.LocalDate;
// import java.time.LocalDateTime;
// import java.time.ZoneId;
// import java.util.Date;
// import java.util.List;
//
// import static org.assertj.core.api.Assertions.assertThat;
//
// class ApplicationMapperTest {
//
//     private final ApplicationMapper mapper = new ApplicationMapper();
//
//     @Test
//     void toSummary_mapsEffectiveValues() {
//         LocalDateTime modified = LocalDateTime.of(2026, 5, 24, 13, 0);
//         Employee app = baseApplication();
//         app.setLastModificationDate(modified);
//         app.setApplicationType(ApplicationType.STEM_OPT);
//         app.setStatus(ApplicationStatus.PENDING_REVIEW);
//
//         ApplicationSummaryResponse summary = mapper.toSummary(app);
//
//         assertThat(summary.id()).isEqualTo("app-1");
//         assertThat(summary.legalFullName()).isEqualTo("Charles Liu");
//         assertThat(summary.email()).isEqualTo("charles@example.com");
//         assertThat(summary.applicationType()).isEqualTo(ApplicationType.STEM_OPT);
//         assertThat(summary.status()).isEqualTo(ApplicationStatus.PENDING_REVIEW);
//         assertThat(summary.lastModificationDate()).isEqualTo(modified);
//     }
//
//     @Test
//     void toDetail_mapsFormFieldsDocumentsAndMaskedSsn() {
//         OnboardingApplication app = baseApplication();
//         app.setSsn("123-45-6789");
//         app.setDateOfBirth(LocalDate.of(1996, 2, 1));
//         app.setGender("Male");
//         app.setCellPhone("3237818787");
//         app.setWorkPhone("5550001111");
//         app.setHrComment("Looks good");
//
//         OnboardingApplication.VisaStatus visa = OnboardingApplication.VisaStatus.builder()
//                 .visaType("H1-B")
//                 .activeFlag(true)
//                 .startDate(LocalDate.of(2026, 1, 1))
//                 .endDate(LocalDate.of(2027, 1, 1))
//                 .build();
//         app.setVisaStatuses(List.of(visa));
//
//         OnboardingApplication.Address address = OnboardingApplication.Address.builder()
//                 .addressLine1("1 Main St")
//                 .addressLine2("Apt 2")
//                 .city("San Jose")
//                 .state("CA")
//                 .zipCode("95112")
//                 .build();
//         app.setAddresses(List.of(address));
//
//         LocalDateTime documentDate = LocalDateTime.of(2026, 5, 24, 10, 30);
//         app.setDocuments(List.of(ApplicationDocument.builder()
//                 .id("doc-1")
//                 .title("Driver License")
//                 .path("personal-documents/driver-license.png")
//                 .required(true)
//                 .hrComment("Clear image")
//                 .createdAt(documentDate)
//                 .build()));
//
//         ApplicationDetailResponse detail = mapper.toDetail(app);
//
//         assertThat(detail.id()).isEqualTo("app-1");
//         assertThat(detail.legalFullName()).isEqualTo("Charles Liu");
//         assertThat(detail.ssnLastFour()).isEqualTo("6789");
//         assertThat(detail.workAuthorization()).isEqualTo("H1-B");
//         assertThat(detail.authorizationStartDate()).isEqualTo(LocalDate.of(2026, 1, 1));
//         assertThat(detail.authorizationEndDate()).isEqualTo(LocalDate.of(2027, 1, 1));
//         assertThat(detail.currentAddress()).isEqualTo("1 Main St Apt 2 San Jose CA 95112");
//         assertThat(detail.hrComment()).isEqualTo("Looks good");
//         assertThat(detail.documents()).hasSize(1);
//
//         ApplicationDocumentResponse document = detail.documents().get(0);
//         assertThat(document.id()).isEqualTo("doc-1");
//         assertThat(document.title()).isEqualTo("Driver License");
//         assertThat(document.path()).isEqualTo("personal-documents/driver-license.png");
//         assertThat(document.required()).isTrue();
//         assertThat(document.hrComment()).isEqualTo("Clear image");
//         assertThat(document.createdAt()).isEqualTo(documentDate);
//     }
//
//     private Employee baseApplication() {
//         return Employee.builder()
//                 .id("app-1")
//                 .userId("101")
//                 .firstName("Charles")
//                 .lastName("Liu")
//                 .email("charles@example.com")
//                 .startDate(
//                         Date.from(
//                                 LocalDateTime.of(2026, 5, 24, 12, 0)
//                                         .atZone(ZoneId.systemDefault())
//                                         .toInstant()
//                         ))
//                 .build();
//     }
// }
