package com.beaconfire.hiring.dto;

import com.beaconfire.hiring.enums.ApplicationStatus;

public record DecisionResponse(String applicationId, ApplicationStatus status, String message) {}
