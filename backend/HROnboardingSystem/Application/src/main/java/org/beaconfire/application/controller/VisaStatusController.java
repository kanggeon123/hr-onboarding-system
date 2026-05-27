package org.beaconfire.application.controller;

import org.beaconfire.application.dto.ApiResponse;
import org.beaconfire.application.dto.ApplicationTrackingDto;
import org.beaconfire.application.dto.VisaStatusDto;
import org.beaconfire.application.entity.ApplicationStatus;
import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.beaconfire.application.service.ApplicationWorkFlowService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/visa-status")
public class VisaStatusController {

    private final ApplicationWorkFlowService applicationWorkFlowService;

    public VisaStatusController(ApplicationWorkFlowService applicationWorkFlowService) {
        this.applicationWorkFlowService = applicationWorkFlowService;
    }

    // Employee Visa Status Management
    @GetMapping("/employee/{employeeId}")
    // public ApplicationWorkFlow getEmployeeVisaStatus(@PathVariable String employeeId) {
    //     return applicationWorkFlowService.getEmployeeVisaStatus(employeeId);
    // }
    public ApplicationWorkFlow getEmployeeLatestVisaStatus(@PathVariable String employeeId) {
        return applicationWorkFlowService.getEmployeeLatestVisaStatus(employeeId);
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
    public ApplicationWorkFlow createApplication(@RequestParam String employeeId,
                                                 @RequestParam String applicationType,
                                                 @RequestParam ApplicationStatus status) {
        return applicationWorkFlowService.createApplication(employeeId, applicationType, status);
    }

    @PatchMapping("/{id}")
    public ApplicationWorkFlow updateApplication(@PathVariable Integer id,
                                                 @RequestParam ApplicationStatus status,
                                                 @RequestParam(required = false) String comment) {
        return applicationWorkFlowService.updateApplication(id, status, comment);
    }

    @PostMapping("/{id}/employee/{employeeId}/upload/opt")
    public ApiResponse<String> uploadOptDocument(@PathVariable Integer id,
                                                 @PathVariable String employeeId,
                                                 @RequestParam("file") MultipartFile file) {
        return applicationWorkFlowService.handleOptDocumentUpload(id, employeeId, file);
    }
}