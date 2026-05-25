package org.beaconfire.application.service;

import lombok.extern.slf4j.Slf4j;
import org.beaconfire.application.document.Employee;
import org.beaconfire.application.document.VisaStatusDoc;
import org.beaconfire.application.dto.ApplicationTrackingDto;
import org.beaconfire.application.dto.VisaStatusDto;
import org.beaconfire.application.entity.ApplicationStatus;
import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.beaconfire.application.feign.EmployeeClient;
import org.beaconfire.application.repository.ApplicationWorkFlowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationWorkFlowService {

    private final ApplicationWorkFlowRepository applicationWorkFlowRepository;
    private final EmployeeClient employeeClient;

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

        return optRecords.stream().map(record -> {
            String name = null;
            String workAuth = null;
            LocalDate expDate = null;
            Long days = null;

            try {
                Employee emp = employeeClient.getEmployee(record.getEmployeeId())
                        .getData().get("Employee");
                if (emp != null) {
                    name = emp.getFirstName() + " " + emp.getLastName();
                    if (emp.getVisaStatus() != null && !emp.getVisaStatus().isEmpty()) {
                        VisaStatusDoc visa = emp.getVisaStatus().stream()
                                .filter(v -> v.getActiveFlag() != null && v.getActiveFlag())
                                .findFirst()
                                .orElse(emp.getVisaStatus().get(0));
                        workAuth = visa.getVisaType();
                        if (visa.getEndDate() != null) {
                            expDate = toLocalDate(visa.getEndDate());
                            days = ChronoUnit.DAYS.between(LocalDate.now(), expDate);
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to fetch employee info for {}: {}", record.getEmployeeId(), e.getMessage());
            }

            return VisaStatusDto.builder()
                    .employeeId(record.getEmployeeId())
                    .name(name)
                    .workAuthorization(workAuth)
                    .expirationDate(expDate)
                    .daysLeft(days)
                    .documents(null) // TODO: Document Service
                    .applicationId(record.getId())
                    .applicationStatus(record.getStatus().name())
                    .action(getAction(record.getStatus()))
                    .build();
        }).collect(Collectors.toList());
    }

    public List<ApplicationTrackingDto> getApplicationTracking() {
        List<ApplicationWorkFlow> records = applicationWorkFlowRepository
                .findByStatusNotIn(TERMINAL_STATUSES);

        return records.stream().map(record -> {
            String name = null;

            try {
                Employee emp = employeeClient.getEmployee(record.getEmployeeId())
                        .getData().get("Employee");
                if (emp != null) {
                    name = emp.getFirstName() + " " + emp.getLastName();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            return ApplicationTrackingDto.builder()
                    .id(record.getId())
                    .name(name)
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
        return applicationWorkFlowRepository.save(workflow);
    }

    public ApplicationWorkFlow updateApplication(Integer id, ApplicationStatus status, String comment) {
        ApplicationWorkFlow record = applicationWorkFlowRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));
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

    private LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}