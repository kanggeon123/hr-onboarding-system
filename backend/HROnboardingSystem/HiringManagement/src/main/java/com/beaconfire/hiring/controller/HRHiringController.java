package com.beaconfire.hiring.controller;

import com.beaconfire.hiring.dto.*;
import com.beaconfire.hiring.service.ApplicationReviewService;
import com.beaconfire.hiring.service.RegistrationTokenService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hr/hiring")
public class HRHiringController {
    private final RegistrationTokenService tokenService;
    private final ApplicationReviewService reviewService;

    public HRHiringController(RegistrationTokenService tokenService, ApplicationReviewService reviewService) {
        this.tokenService = tokenService;
        this.reviewService = reviewService;
    }

    @PostMapping("/registration-token")
    public GenerateTokenResponse generateRegistrationToken(@Valid @RequestBody GenerateTokenRequest request, @RequestParam Integer userId) {
        // hrUserId will come from the security context once auth is wired in
        return tokenService.generateTokenAndSendEmail(request.email(), userId);
    }

    @GetMapping("/applications")
    public List<ApplicationSummaryResponse> getOngoingApplications() {
        return reviewService.getOngoingApplications();
    }

    @GetMapping("/applications/{id}")
    public ApplicationDetailResponse getApplication(@PathVariable String id) {
        return reviewService.getApplication(id);
    }

    @PatchMapping("/applications/{id}/comment")
    public ApplicationDetailResponse addApplicationComment(@PathVariable String id, @Valid @RequestBody CommentRequest request) {
        return reviewService.addApplicationComment(id, request.comment());
    }

    @PatchMapping("/applications/{applicationId}/documents/{documentId}/comment")
    public ApplicationDetailResponse addDocumentComment(@PathVariable String applicationId,
                                                        @PathVariable String documentId,
                                                        @Valid @RequestBody CommentRequest request) {
        return reviewService.addDocumentComment(applicationId, documentId, request.comment());
    }

    @PostMapping("/applications/{id}/approve")
    public DecisionResponse approve(@PathVariable String id) {
        return reviewService.approve(id);
    }

    @PostMapping("/applications/{id}/reject")
    public DecisionResponse reject(@PathVariable String id, @Valid @RequestBody RejectApplicationRequest request) {
        return reviewService.reject(id, request.comment());
    }
}
