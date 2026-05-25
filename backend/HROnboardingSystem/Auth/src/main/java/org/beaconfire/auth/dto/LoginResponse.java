package org.beaconfire.auth.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class LoginResponse {

    private String token;
    private Integer userId;
    private String username;
    private String email;
    private List<String> roles;
}
