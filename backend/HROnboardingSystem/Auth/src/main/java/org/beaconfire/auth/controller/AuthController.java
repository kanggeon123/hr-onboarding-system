package org.beaconfire.auth.controller;

import org.beaconfire.auth.dto.ApiResponse;
import org.beaconfire.auth.dto.RegisterRequest;
import org.beaconfire.auth.dto.ValidateTokenResponse;
import org.beaconfire.auth.service.RegistrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegistrationService registrationService;

    public AuthController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/registration/validate")
    public ResponseEntity<ApiResponse<ValidateTokenResponse>> validateToken(
            @RequestParam String token) {
        boolean valid = registrationService.validateToken(token);
        return ResponseEntity.ok(
                new ApiResponse<>("Validate token successfully", new ValidateTokenResponse(valid)));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(
            @Valid @RequestBody RegisterRequest request) {
        registrationService.register(request);
        return ResponseEntity.ok(
                new ApiResponse<>("User has registered successfully.", null));
    }
}
