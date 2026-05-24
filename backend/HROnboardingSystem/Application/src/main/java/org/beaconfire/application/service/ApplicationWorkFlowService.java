package org.beaconfire.application.service;

import org.beaconfire.application.dto.ApplicationTrackingDto;
import org.beaconfire.application.dto.VisaStatusDto;
import org.beaconfire.application.entity.ApplicationStatus;
import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.beaconfire.application.repository.ApplicationWorkFlowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationWorkFlowService {

    private final ApplicationWorkFlowRepository applicationWorkFlowRepository;

    private static final List<ApplicationStatus> TERMINAL_STATUSES =
            Arrays.asList(ApplicationStatus.APPROVED, ApplicationStatus.REJECTED);


    // Employee Visa Status Management
    public ApplicationWorkFlow getEmployeeVisaStatus(String employeeId) {
        List<ApplicationWorkFlow> records = applicationWorkFlowRepository.findByEmployeeId(employeeId);
        if (records.isEmpty()) {
            return null;
        }
        return records.get(records.size() - 1);
    }

    // HR Visa Status Management
    public List<VisaStatusDto> getAllVisaStatuses() {
        List<ApplicationWorkFlow> optRecords = applicationWorkFlowRepository.findLatestByTypePerEmployee("OPT");

        // TODO: Feign

        return optRecords.stream().map(record -> {
            return VisaStatusDto.builder()
                    .employeeId(record.getEmployeeId())
                    .name(null)                 // TODO: Feign
                    .workAuthorization(null)
                    .expirationDate(null)
                    .daysLeft(null)
                    .documents(null)
                    .applicationId(record.getId())
                    .applicationStatus(record.getStatus().name())
                    .action(getAction(record.getStatus()))
                    .build();
        }).collect(Collectors.toList());
    }

    public List<ApplicationTrackingDto> getApplicationTracking() {
        List<ApplicationWorkFlow> records = applicationWorkFlowRepository
                .findByStatusNotIn(TERMINAL_STATUSES);

        // TODO: Feign

        return records.stream().map(record -> {
            return ApplicationTrackingDto.builder()
                    .id(record.getId())
                    .name(null) // TODO: Feign
                    .applicationType(record.getApplicationType())
                    .status(record.getStatus().name())
                    .lastModificationDate(record.getLastModificationDate())
                    .build();
        }).collect(Collectors.toList());
    }

    // application
    public ApplicationWorkFlow createApplication(String employeeId, String applicationType, ApplicationStatus status) {
        List<ApplicationWorkFlow> existing = applicationWorkFlowRepository.findByEmployeeId(employeeId);
        boolean hasActive = existing.stream()
                .filter(r -> r.getApplicationType().equals(applicationType))
                .anyMatch(r -> r.getStatus() != ApplicationStatus.APPROVED && r.getStatus() != ApplicationStatus.REJECTED);
        if (hasActive) {
            throw new RuntimeException("Employee already has an active " + applicationType + " application");
        }

        ApplicationWorkFlow workflow = new ApplicationWorkFlow();
        workflow.setEmployeeId(employeeId);
        workflow.setApplicationType(applicationType);
        workflow.setStatus(status);
        workflow.setCreateDate(LocalDateTime.now());
        workflow.setLastModificationDate(LocalDateTime.now());
        return applicationWorkFlowRepository.save(workflow);
    }

    public ApplicationWorkFlow updateApplication(Integer id, ApplicationStatus status, String comment) {
        ApplicationWorkFlow record = applicationWorkFlowRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        record.setLastModificationDate(LocalDateTime.now());
        record.setStatus(status);
        if (comment != null) {
            record.setComment(comment);
        }
        return applicationWorkFlowRepository.save(record);
    }

    // helper
    private String getAction(ApplicationStatus status) {
        switch (status) {
            case PENDING_REVIEW:
                return "APPROVE_OR_REJECT";
            case PENDING_I20:
            case PENDING_RECEIPT:
            case PENDING_EAD:
                return "REJECT";
            case APPROVED:
            case REJECTED:
                return "NONE";
            default:
                return "NONE";
        }
    }
}