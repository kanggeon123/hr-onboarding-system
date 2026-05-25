package com.beaconfire.hiring.service;

import com.beaconfire.hiring.dto.ApplicationDetailResponse;
import com.beaconfire.hiring.dto.ApplicationDocumentResponse;
import com.beaconfire.hiring.dto.ApplicationSummaryResponse;
import com.beaconfire.hiring.entity.ApplicationDocument;
import com.beaconfire.hiring.entity.OnboardingApplication;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ApplicationMapper {
    public ApplicationSummaryResponse toSummary(OnboardingApplication app) {
        return new ApplicationSummaryResponse(
                app.getId(),
                app.getLegalFullName(),
                app.getEmail(),
                app.getEffectiveApplicationType(),
                app.getEffectiveStatus(),
                app.getEffectiveLastModificationDate()
        );
    }

    public ApplicationDocumentResponse toDocument(ApplicationDocument doc) {
        return new ApplicationDocumentResponse(
                doc.getId(),
                doc.getTitle(),
                doc.getPath(),
                Boolean.TRUE.equals(doc.getRequired()),
                doc.getHrComment(),
                doc.getCreatedAt() == null ? LocalDateTime.now() : doc.getCreatedAt()
        );
    }

    public ApplicationDetailResponse toDetail(OnboardingApplication app) {
        return new ApplicationDetailResponse(
                app.getId(),
                app.getUserId(),
                app.getLegalFullName(),
                app.getFirstName(),
                app.getLastName(),
                app.getMiddleName(),
                app.getPreferredName(),
                app.getEmail(),
                app.getCellPhone(),
                app.getWorkPhone(),
                app.getSsnLastFour(),
                app.getDateOfBirth(),
                app.getGender(),
                app.getWorkAuthorization(),
                app.getAuthorizationStartDate(),
                app.getAuthorizationEndDate(),
                app.getCurrentAddress(),
                app.getEffectiveStatus(),
                app.getEffectiveApplicationType(),
                app.getHrComment(),
                app.getEffectiveCreatedAt(),
                app.getEffectiveLastModificationDate(),
                app.getDocuments().stream().map(this::toDocument).toList()
        );
    }
}
