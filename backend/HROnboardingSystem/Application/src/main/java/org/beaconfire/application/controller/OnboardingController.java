package org.beaconfire.application.controller;

import org.beaconfire.application.document.Employee;
import org.beaconfire.application.dto.ApiResponse;
import org.beaconfire.application.dto.ApplicationWorkFlowResult;
import org.beaconfire.application.service.OnboardingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/application")
public class OnboardingController {

    private final OnboardingService onboardingService;

    public OnboardingController(OnboardingService onboardingService) {
        this.onboardingService = onboardingService;
    }

    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<Map<String, String>>> submit(@RequestBody Employee employee) {
        System.out.println(employee);
        String employeeId = onboardingService.submitOnboarding(employee);
        Map<String, String> data = new HashMap<>();
        data.put("EmployeeID", employeeId);
        ApiResponse<Map<String, String>> response = new ApiResponse<>("Onboarding form submitted successfully", data);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{employeeId}")
    public ResponseEntity<ApiResponse<Map<String, ApplicationWorkFlowResult>>> getStatus(
            @PathVariable String employeeId) {
        ApplicationWorkFlowResult result = onboardingService.getApplicationStatus(employeeId);
        Map<String, ApplicationWorkFlowResult> data = new HashMap<>();
        data.put("ApplicationWorkFlow", result);
        ApiResponse<Map<String, ApplicationWorkFlowResult>> response = new ApiResponse<>("Status checked successfully", data);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{employeeId}")
    public ResponseEntity<ApiResponse<Map<String, Employee>>> getEmployee(
            @PathVariable String employeeId) {
        Employee employee = onboardingService.getEmployee(employeeId);
        Map<String, Employee> data = new HashMap<>();
        data.put("Employee", employee);
        ApiResponse<Map<String, Employee>> response =
                new ApiResponse<>("Employee retrieved successfully", data);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{employeeId}/revise")
    public ResponseEntity<ApiResponse<Void>> revise(
            @PathVariable String employeeId,
            @RequestBody Employee employee) {
        onboardingService.reviseOnboarding(employeeId, employee);
        ApiResponse<Void> response = new ApiResponse<>("Revise Onboarding form successfully", null);
        return ResponseEntity.ok(response);
    }
}
