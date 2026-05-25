package com.beaconfire.hiring.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record GenerateTokenRequest(@NotBlank @Email String email) {}
