package org.beaconfire.application.exception;

public class UploadFailedException extends RuntimeException {
    public UploadFailedException() {
        super("Upload failed, please try again.");
    }

    public UploadFailedException(String message) {
        super(message);
    }

    public UploadFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
