package com.beaconfire.hiring.service;

import com.beaconfire.hiring.dto.ApplicationDetailResponse;
import com.beaconfire.hiring.dto.ApplicationSummaryResponse;
import com.beaconfire.hiring.dto.DecisionResponse;
import com.beaconfire.hiring.entity.ApplicationDocument;
import com.beaconfire.hiring.entity.OnboardingApplication;
import com.beaconfire.hiring.enums.ApplicationStatus;
import com.beaconfire.hiring.enums.ApplicationType;
import com.beaconfire.hiring.exception.ResourceNotFoundException;
import com.beaconfire.hiring.repository.OnboardingApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationReviewServiceTest {

    @Mock
    private OnboardingApplicationRepository applicationRepository;

    @Mock
    private EmailService emailService;

    private ApplicationReviewService service;

    @BeforeEach
    void setUp() {
        service = new ApplicationReviewService(applicationRepository, new ApplicationMapper(), emailService);
    }

    @Test
    void getOngoingApplications_filtersCompletedAndSortsNewestFirst() {
        OnboardingApplication olderOpen = application("open-old", "Amy", "Chen", ApplicationStatus.OPEN,
                LocalDateTime.of(2026, 5, 20, 10, 0));
        OnboardingApplication newerRejected = application("rejected-new", "Brian", "Patel", ApplicationStatus.REJECTED,
                LocalDateTime.of(2026, 5, 24, 13, 0));
        OnboardingApplication completed = application("completed", "Done", "User", ApplicationStatus.COMPLETED,
                LocalDateTime.of(2026, 5, 25, 13, 0));
        when(applicationRepository.findAll()).thenReturn(List.of(olderOpen, completed, newerRejected));

        List<ApplicationSummaryResponse> result = service.getOngoingApplications();

        assertThat(result).extracting(ApplicationSummaryResponse::id)
                .containsExactly("rejected-new", "open-old");
    }

    @Test
    void getApplication_normalizesMissingValuesAndDocumentDefaults() {
        OnboardingApplication app = OnboardingApplication.builder()
                .id("app-1")
                .firstName("Charles")
                .lastName("Liu")
                .email("charles@example.com")
                .documents(new ArrayList<>(List.of(ApplicationDocument.builder()
                        .title("Passport")
                        .path("docs/passport.pdf")
                        .build())))
                .build();
        when(applicationRepository.findById("app-1")).thenReturn(Optional.of(app));

        ApplicationDetailResponse result = service.getApplication("app-1");

        assertThat(result.status()).isEqualTo(ApplicationStatus.OPEN);
        assertThat(result.applicationType()).isEqualTo(ApplicationType.ONBOARDING);
        assertThat(result.createdAt()).isNotNull();
        assertThat(result.lastModificationDate()).isNotNull();
        assertThat(result.documents()).hasSize(1);
        assertThat(result.documents().get(0).id()).isNotBlank();
        assertThat(result.documents().get(0).required()).isFalse();
    }

    @Test
    void addApplicationComment_savesCommentAndUpdatesModificationDate() {
        OnboardingApplication app = application("app-1", "Charles", "Liu", ApplicationStatus.OPEN,
                LocalDateTime.of(2026, 5, 20, 10, 0));
        when(applicationRepository.findById("app-1")).thenReturn(Optional.of(app));
        when(applicationRepository.save(any(OnboardingApplication.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApplicationDetailResponse result = service.addApplicationComment("app-1", "Please fix address");

        assertThat(result.hrComment()).isEqualTo("Please fix address");
        ArgumentCaptor<OnboardingApplication> captor = ArgumentCaptor.forClass(OnboardingApplication.class);
        verify(applicationRepository).save(captor.capture());
        assertThat(captor.getValue().getHrComment()).isEqualTo("Please fix address");
        assertThat(captor.getValue().getLastModificationDate()).isAfter(LocalDateTime.of(2026, 5, 20, 10, 0));
    }

    @Test
    void addDocumentComment_updatesMatchingDocument() {
        ApplicationDocument document = ApplicationDocument.builder()
                .id("doc-1")
                .title("I-20")
                .path("docs/i20.pdf")
                .required(true)
                .build();
        OnboardingApplication app = application("app-1", "Charles", "Liu", ApplicationStatus.OPEN,
                LocalDateTime.of(2026, 5, 20, 10, 0));
        app.setDocuments(new ArrayList<>(List.of(document)));
        when(applicationRepository.findById("app-1")).thenReturn(Optional.of(app));
        when(applicationRepository.save(any(OnboardingApplication.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApplicationDetailResponse result = service.addDocumentComment("app-1", "doc-1", "Wrong file");

        assertThat(result.documents()).hasSize(1);
        assertThat(result.documents().get(0).hrComment()).isEqualTo("Wrong file");
    }

    @Test
    void addDocumentComment_whenDocumentMissing_throwsResourceNotFound() {
        OnboardingApplication app = application("app-1", "Charles", "Liu", ApplicationStatus.OPEN,
                LocalDateTime.of(2026, 5, 20, 10, 0));
        app.setDocuments(new ArrayList<>());
        when(applicationRepository.findById("app-1")).thenReturn(Optional.of(app));

        assertThatThrownBy(() -> service.addDocumentComment("app-1", "missing-doc", "Wrong file"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Document not found");
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void approve_marksCompletedSavesAndEmailsEmployee() {
        OnboardingApplication app = application("app-1", "Charles", "Liu", ApplicationStatus.OPEN,
                LocalDateTime.of(2026, 5, 20, 10, 0));
        app.setEmail("charles@example.com");
        when(applicationRepository.findById("app-1")).thenReturn(Optional.of(app));

        DecisionResponse response = service.approve("app-1");

        assertThat(response.applicationId()).isEqualTo("app-1");
        assertThat(response.status()).isEqualTo(ApplicationStatus.COMPLETED);
        assertThat(response.message()).contains("approved");
        verify(applicationRepository).save(app);
        verify(emailService).sendApplicationDecisionEmail(
                "charles@example.com", "APPROVED", "Your onboarding application has been approved.");
    }

    @Test
    void reject_marksRejectedSavesCommentAndEmailsEmployee() {
        OnboardingApplication app = application("app-1", "Charles", "Liu", ApplicationStatus.OPEN,
                LocalDateTime.of(2026, 5, 20, 10, 0));
        app.setEmail("charles@example.com");
        when(applicationRepository.findById("app-1")).thenReturn(Optional.of(app));

        DecisionResponse response = service.reject("app-1", "Missing driver's license");

        assertThat(response.applicationId()).isEqualTo("app-1");
        assertThat(response.status()).isEqualTo(ApplicationStatus.REJECTED);
        assertThat(app.getHrComment()).isEqualTo("Missing driver's license");
        verify(applicationRepository).save(app);
        verify(emailService).sendApplicationDecisionEmail("charles@example.com", "REJECTED", "Missing driver's license");
    }

    @Test
    void approve_whenApplicationAlreadyCompleted_throwsAndDoesNotEmail() {
        OnboardingApplication app = application("app-1", "Charles", "Liu", ApplicationStatus.COMPLETED,
                LocalDateTime.of(2026, 5, 20, 10, 0));
        when(applicationRepository.findById("app-1")).thenReturn(Optional.of(app));

        assertThatThrownBy(() -> service.approve("app-1"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Completed applications cannot be changed");
        verify(applicationRepository, never()).save(any());
        verify(emailService, never()).sendApplicationDecisionEmail(any(), any(), any());
    }

    @Test
    void getApplication_whenApplicationMissing_throwsResourceNotFound() {
        when(applicationRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getApplication("missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Application not found");
    }

    private OnboardingApplication application(String id, String firstName, String lastName,
                                             ApplicationStatus status, LocalDateTime modified) {
        return OnboardingApplication.builder()
                .id(id)
                .firstName(firstName)
                .lastName(lastName)
                .email(firstName.toLowerCase() + "@example.com")
                .status(status)
                .applicationType(ApplicationType.ONBOARDING)
                .createdAt(modified.minusDays(1))
                .lastModificationDate(modified)
                .documents(new ArrayList<>())
                .build();
    }
}
