package org.beaconfire.auth.exception;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceExceptionAspect {

    private static final Logger log = LoggerFactory.getLogger(ServiceExceptionAspect.class);

    @Around("execution(* org.beaconfire.auth.service..*(..))")
    public Object handleServiceExceptions(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            return joinPoint.proceed();
        } catch (AuthException ex) {
            throw ex;
        } catch (InternalAuthenticationServiceException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof AuthException) {
                throw (AuthException) cause;
            }
            log.error("Authentication service error in {}: {}", joinPoint.getSignature().getName(), ex.getMessage(), ex);
            throw new AuthException("Authentication failed", HttpStatus.UNAUTHORIZED);
        } catch (AuthenticationException ex) {
            // e.g. BadCredentialsException — must reach GlobalExceptionHandler unchanged
            throw ex;
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid argument in {}: {}", joinPoint.getSignature().getName(), ex.getMessage());
            throw new AuthException(ex.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception ex) {
            log.error("Unexpected error in {}: {}", joinPoint.getSignature().getName(), ex.getMessage(), ex);
            throw new AuthException("An unexpected error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
