package org.beaconfire.auth.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = new MockHttpServletRequest("POST", "/api/auth/login");
    }

    @Test
    void handleAuthExceptionReturnsConfiguredStatus() {
        ResponseEntity<ApiErrorResponse> response = handler.handleAuthException(
                new AuthException("Email already exists", HttpStatus.CONFLICT),
                request
        );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Email already exists", response.getBody().getMessage());
    }

    @Test
    void handleBadCredentialsReturnsFriendlyMessage() {
        ResponseEntity<ApiErrorResponse> response = handler.handleBadCredentials(
                new BadCredentialsException("Bad credentials"),
                request
        );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid username/email or password", response.getBody().getMessage());
    }

    @Test
    void unwrapsAuthExceptionFromInternalAuthenticationServiceException() {
        AuthException cause = new AuthException("User account is inactive", HttpStatus.FORBIDDEN);

        ResponseEntity<ApiErrorResponse> response = handler.handleInternalAuthentication(
                new InternalAuthenticationServiceException("load user failed", cause),
                request
        );

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("User account is inactive", response.getBody().getMessage());
    }

    @Test
    void handleValidationReturnsFieldMessages() throws NoSuchMethodException {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "registerRequest");
        bindingResult.addError(new FieldError("registerRequest", "password", "password must be at least 8 characters"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(
                null,
                bindingResult
        );

        ResponseEntity<ApiErrorResponse> response = handler.handleValidation(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("password must be at least 8 characters"));
    }
}
