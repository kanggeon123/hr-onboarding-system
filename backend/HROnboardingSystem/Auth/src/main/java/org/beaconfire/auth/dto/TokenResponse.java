package org.beaconfire.auth.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class TokenResponse {

    private String token;
    private String email;
    private LocalDateTime expirationDate;
    private String registrationLink;
    private String message;
}
