package com.beaconfire.hiring.dto;

import com.beaconfire.hiring.enums.ApplicationStatus;
import com.beaconfire.hiring.enums.ApplicationType;

import java.time.LocalDateTime;

public record ApplicationSummaryResponse(
        String id,
        String legalFullName,
        String email,
        ApplicationType applicationType,
        ApplicationStatus status,
        LocalDateTime lastModificationDate
) {}
