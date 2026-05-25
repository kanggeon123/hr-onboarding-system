package org.beaconfire.auth.exception;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ServiceExceptionAspectTest {

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private Signature signature;

    private ServiceExceptionAspect aspect;

    @BeforeEach
    void setUp() {
        aspect = new ServiceExceptionAspect();
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("login");
    }

    @Test
    void rethrowsAuthException() throws Throwable {
        AuthException authException = new AuthException("Username already exists", HttpStatus.CONFLICT);
        when(joinPoint.proceed()).thenThrow(authException);

        AuthException thrown = assertThrows(AuthException.class, () -> aspect.handleServiceExceptions(joinPoint));

        assertEquals(authException, thrown);
    }

    @Test
    void rethrowsBadCredentialsException() throws Throwable {
        when(joinPoint.proceed()).thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class, () -> aspect.handleServiceExceptions(joinPoint));
    }

    @Test
    void unwrapsAuthExceptionFromInternalAuthenticationServiceException() throws Throwable {
        AuthException cause = new AuthException("User has no assigned roles", HttpStatus.FORBIDDEN);
        when(joinPoint.proceed()).thenThrow(new InternalAuthenticationServiceException("load user failed", cause));

        AuthException thrown = assertThrows(AuthException.class, () -> aspect.handleServiceExceptions(joinPoint));

        assertEquals("User has no assigned roles", thrown.getMessage());
        assertEquals(HttpStatus.FORBIDDEN, thrown.getStatus());
    }
}
