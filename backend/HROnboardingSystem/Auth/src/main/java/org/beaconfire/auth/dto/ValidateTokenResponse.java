package org.beaconfire.auth.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ValidateTokenResponse {

    private boolean valid;
    private String email;
    private LocalDateTime expirationDate;
    private String message;
}
