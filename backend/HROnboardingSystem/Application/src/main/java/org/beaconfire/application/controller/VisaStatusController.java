package org.beaconfire.application.controller;

import org.beaconfire.application.dto.ApplicationTrackingDto;
import org.beaconfire.application.dto.VisaStatusDto;
import org.beaconfire.application.entity.ApplicationStatus;
import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.beaconfire.application.service.ApplicationWorkFlowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/visa-status")
public class VisaStatusController {

    private final ApplicationWorkFlowService applicationWorkFlowService;

    public VisaStatusController(ApplicationWorkFlowService applicationWorkFlowService) {
        this.applicationWorkFlowService = applicationWorkFlowService;
    }

    // Employee Visa Status Management
    @GetMapping("/employee/{employeeId}")
    public ApplicationWorkFlow getEmployeeVisaStatus(@PathVariable String employeeId) {
        return applicationWorkFlowService.getEmployeeVisaStatus(employeeId);
    }

    // HR Visa Status Management
    @GetMapping("/all")
    public List<VisaStatusDto> getAllVisaStatuses() {
        return applicationWorkFlowService.getAllVisaStatuses();
    }

    @GetMapping("/tracking")
    public List<ApplicationTrackingDto> getApplicationTracking() {
        return applicationWorkFlowService.getApplicationTracking();
    }

    // application
    @PostMapping
    public ResponseEntity<?> createApplication(@RequestParam String employeeId,
                                               @RequestParam String applicationType,
                                               @RequestParam ApplicationStatus status) {
        try {
            return ResponseEntity.ok(applicationWorkFlowService.createApplication(employeeId, applicationType, status));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updateApplication(@PathVariable Integer id,
                                               @RequestParam ApplicationStatus status,
                                               @RequestParam(required = false) String comment) {
        try {
            return ResponseEntity.ok(applicationWorkFlowService.updateApplication(id, status, comment));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}