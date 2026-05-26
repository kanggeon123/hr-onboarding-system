package org.beaconfire.application.entity;

public enum ApplicationStatus {
    PENDING_I20,
    PENDING_RECEIPT,
    PENDING_EAD,
    PENDING_REVIEW,
    REJECTED_I20,
    REJECTED_RECEIPT,
    REJECTED_EAD,
    APPROVED,
    PENDING,
    REJECTED
}