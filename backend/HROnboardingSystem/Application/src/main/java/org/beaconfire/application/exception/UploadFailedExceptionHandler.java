package org.beaconfire.application.exception;

import org.beaconfire.application.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class UploadFailedExceptionHandler {

    @ExceptionHandler(UploadFailedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUploadFailedException(UploadFailedException ex) {
        ApiResponse<Void> response = new ApiResponse<Void>(ex.getMessage(), null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }


}
