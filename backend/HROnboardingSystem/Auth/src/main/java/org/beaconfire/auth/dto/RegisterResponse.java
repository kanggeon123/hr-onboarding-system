package org.beaconfire.auth.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RegisterResponse {

    private Integer userId;
    private String username;
    private String email;
    private String message;
}
