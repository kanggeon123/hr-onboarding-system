package org.beaconfire.auth.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class GenerateTokenRequest {

    @NotBlank(message = "email is required")
    @Email(message = "email must be valid")
    private String email;
}
