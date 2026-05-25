package org.beaconfire.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.beaconfire.auth.dto.GenerateTokenRequest;
import org.beaconfire.auth.dto.TokenResponse;
import org.beaconfire.auth.dto.ValidateTokenResponse;
import org.beaconfire.auth.service.RegistrationTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth/tokens")
@RequiredArgsConstructor
@Tag(name = "Registration Token", description = "HR registration token management")
public class RegistrationTokenController {

    private final RegistrationTokenService registrationTokenService;

    @PostMapping
    @PreAuthorize("hasRole('HR')")
    @Operation(summary = "HR generates a registration token for a new hire")
    public ResponseEntity<TokenResponse> generateToken(@Valid @RequestBody GenerateTokenRequest request) {
        return ResponseEntity.ok(registrationTokenService.generateToken(request));
    }

    @GetMapping("/validate")
    @Operation(summary = "Validate registration token before employee registration")
    public ResponseEntity<ValidateTokenResponse> validateToken(
            @RequestParam String token,
            @RequestParam(required = false) String email
    ) {
        return ResponseEntity.ok(registrationTokenService.validateToken(token, email));
    }
}
