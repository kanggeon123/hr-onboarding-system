package org.beaconfire.application.exception;

import org.beaconfire.application.dto.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class ExceptionTest {

    // -----------------------------------------------------------------------
    // ApplicationNotFoundException
    // -----------------------------------------------------------------------

    @Test
    void applicationNotFoundException_messageContainsEmployeeId() {
        ApplicationNotFoundException ex = new ApplicationNotFoundException("EMP-001");

        assertThat(ex.getMessage()).isEqualTo("No application found for employee: EMP-001");
        assertThat(ex).isInstanceOf(RuntimeException.class);
    }

    @Test
    void applicationNotFoundException_differentEmployeeId() {
        ApplicationNotFoundException ex = new ApplicationNotFoundException("EMP-999");

        assertThat(ex.getMessage()).contains("EMP-999");
    }

    // -----------------------------------------------------------------------
    // UploadFailedException
    // -----------------------------------------------------------------------

    @Test
    void uploadFailedException_messageAndCause() {
        RuntimeException cause = new RuntimeException("IO error");
        UploadFailedException ex = new UploadFailedException("Failed to upload file: test.pdf", cause);

        assertThat(ex.getMessage()).isEqualTo("Failed to upload file: test.pdf");
        assertThat(ex.getCause()).isSameAs(cause);
        assertThat(ex).isInstanceOf(RuntimeException.class);
    }

    // -----------------------------------------------------------------------
    // ApplicationNotFoundExceptionHandler
    // -----------------------------------------------------------------------

    @Test
    void applicationNotFoundExceptionHandler_returns404WithMessage() {
        ApplicationNotFoundExceptionHandler handler = new ApplicationNotFoundExceptionHandler();
        ApplicationNotFoundException ex = new ApplicationNotFoundException("EMP-001");

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleApplicationNotFoundException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).contains("EMP-001");
        assertThat(response.getBody().getData()).isNull();
    }

    // -----------------------------------------------------------------------
    // UploadFailedExceptionHandler
    // -----------------------------------------------------------------------

    @Test
    void uploadFailedExceptionHandler_returns500WithMessage() {
        UploadFailedExceptionHandler handler = new UploadFailedExceptionHandler();
        UploadFailedException ex =
                new UploadFailedException("Failed to upload file: doc.pdf", new RuntimeException());

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleUploadFailedException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Failed to upload file: doc.pdf");
        assertThat(response.getBody().getData()).isNull();
    }

    // -----------------------------------------------------------------------
    // GlobalExceptionHandler
    // -----------------------------------------------------------------------

    @Test
    void globalExceptionHandler_applicationNotFound_returns404() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ApplicationNotFoundException ex = new ApplicationNotFoundException("EMP-999");

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleApplicationNotFound(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).contains("EMP-999");
    }

    @Test
    void globalExceptionHandler_runtimeException_returns400() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        RuntimeException ex = new RuntimeException("Employee already has an active OPT application");

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleRuntimeException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage())
                .isEqualTo("Employee already has an active OPT application");
    }

    @Test
    void globalExceptionHandler_genericException_returns500() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        Exception ex = new Exception("Unexpected server error");

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Unexpected server error");
    }
}
