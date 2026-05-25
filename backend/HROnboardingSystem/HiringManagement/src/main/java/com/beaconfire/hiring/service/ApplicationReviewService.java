package com.beaconfire.hiring.service;

import com.beaconfire.hiring.dto.ApplicationDetailResponse;
import com.beaconfire.hiring.dto.ApplicationSummaryResponse;
import com.beaconfire.hiring.dto.DecisionResponse;
import com.beaconfire.hiring.entity.ApplicationDocument;
import com.beaconfire.hiring.entity.OnboardingApplication;
import com.beaconfire.hiring.enums.ApplicationStatus;
import com.beaconfire.hiring.exception.ResourceNotFoundException;
import com.beaconfire.hiring.repository.OnboardingApplicationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class ApplicationReviewService {
    private final OnboardingApplicationRepository applicationRepository;
    private final ApplicationMapper mapper;
    private final EmailService emailService;

    public ApplicationReviewService(OnboardingApplicationRepository applicationRepository,
                                    ApplicationMapper mapper,
                                    EmailService emailService) {
        this.applicationRepository = applicationRepository;
        this.mapper = mapper;
        this.emailService = emailService;
    }

    public List<ApplicationSummaryResponse> getOngoingApplications() {
        return applicationRepository.findAll().stream()
                .filter(app -> app.getEffectiveStatus() != ApplicationStatus.COMPLETED)
                .sorted(Comparator.comparing(OnboardingApplication::getEffectiveLastModificationDate).reversed())
                .map(mapper::toSummary)
                .toList();
    }

    public ApplicationDetailResponse getApplication(String id) {
        return mapper.toDetail(findApplication(id));
    }

    public ApplicationDetailResponse addApplicationComment(String id, String comment) {
        OnboardingApplication app = findApplication(id);
        app.setHrComment(comment);
        touch(app);
        return mapper.toDetail(applicationRepository.save(app));
    }

    public ApplicationDetailResponse addDocumentComment(String applicationId, String documentId, String comment) {
        OnboardingApplication app = findApplication(applicationId);
        ApplicationDocument document = app.getDocuments().stream()
                .filter(doc -> documentId.equals(doc.getId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));
        document.setHrComment(comment);
        touch(app);
        return mapper.toDetail(applicationRepository.save(app));
    }

    public DecisionResponse approve(String id) {
        OnboardingApplication app = findApplication(id);
        ensureDecisionAllowed(app);
        app.setStatus(ApplicationStatus.COMPLETED);
        touch(app);
        applicationRepository.save(app);
        emailService.sendApplicationDecisionEmail(app.getEmail(), "APPROVED", "Your onboarding application has been approved.");
        return new DecisionResponse(app.getId(), app.getEffectiveStatus(), "Application approved and marked Completed");
    }

    public DecisionResponse reject(String id, String comment) {
        OnboardingApplication app = findApplication(id);
        ensureDecisionAllowed(app);
        app.setStatus(ApplicationStatus.REJECTED);
        app.setHrComment(comment);
        touch(app);
        applicationRepository.save(app);
        emailService.sendApplicationDecisionEmail(app.getEmail(), "REJECTED", comment);
        return new DecisionResponse(app.getId(), app.getEffectiveStatus(), "Application rejected and employee notified");
    }

    private OnboardingApplication findApplication(String id) {
        OnboardingApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
        normalizeForHiringReview(app);
        return app;
    }

    private void normalizeForHiringReview(OnboardingApplication app) {
        LocalDateTime now = LocalDateTime.now();
        if (app.getCreatedAt() == null) {
            app.setCreatedAt(now);
        }
        if (app.getLastModificationDate() == null) {
            app.setLastModificationDate(app.getCreatedAt());
        }
        if (app.getStatus() == null) {
            app.setStatus(ApplicationStatus.OPEN);
        }
        if (app.getApplicationType() == null) {
            app.setApplicationType(com.beaconfire.hiring.enums.ApplicationType.ONBOARDING);
        }
        if (app.getDocuments() != null) {
            app.getDocuments().forEach(doc -> {
                if (doc.getId() == null || doc.getId().isBlank()) {
                    doc.setId(UUID.randomUUID().toString());
                }
                if (doc.getCreatedAt() == null) {
                    doc.setCreatedAt(app.getCreatedAt());
                }
                if (doc.getRequired() == null) {
                    doc.setRequired(false);
                }
            });
        }
    }

    private void touch(OnboardingApplication app) {
        normalizeForHiringReview(app);
        app.setLastModificationDate(LocalDateTime.now());
    }

    private void ensureDecisionAllowed(OnboardingApplication app) {
        if (app.getEffectiveStatus() == ApplicationStatus.COMPLETED) {
            throw new IllegalStateException("Completed applications cannot be changed");
        }
    }
}
