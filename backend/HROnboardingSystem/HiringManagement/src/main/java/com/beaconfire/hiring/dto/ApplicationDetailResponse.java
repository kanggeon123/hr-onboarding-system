package com.beaconfire.hiring.dto;

import com.beaconfire.hiring.enums.ApplicationStatus;
import com.beaconfire.hiring.enums.ApplicationType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ApplicationDetailResponse(
        String id,
        Long userId,
        String legalFullName,
        String firstName,
        String lastName,
        String middleName,
        String preferredName,
        String email,
        String cellPhone,
        String workPhone,
        String ssnLastFour,
        LocalDate dateOfBirth,
        String gender,
        String workAuthorization,
        LocalDate authorizationStartDate,
        LocalDate authorizationEndDate,
        String currentAddress,
        ApplicationStatus status,
        ApplicationType applicationType,
        String hrComment,
        LocalDateTime createdAt,
        LocalDateTime lastModificationDate,
        List<ApplicationDocumentResponse> documents
) {}
