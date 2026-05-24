package org.beaconfire.application.exception;

public class ApplicationNotFoundException extends RuntimeException {
    public ApplicationNotFoundException(String employeeId) {
        super("No application found for employee: " + employeeId);
    }
}
