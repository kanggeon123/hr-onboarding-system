package com.beaconfire.hiring.dto;

import java.time.LocalDateTime;

public record GenerateTokenResponse(String email, String token, String registrationLink, LocalDateTime expiresAt) {}
