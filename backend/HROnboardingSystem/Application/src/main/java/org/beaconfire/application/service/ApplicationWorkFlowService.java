package org.beaconfire.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.beaconfire.application.document.Employee;
import org.beaconfire.application.document.VisaStatusDoc;
import org.beaconfire.application.dto.*;
import org.beaconfire.application.entity.ApplicationStatus;
import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.beaconfire.application.feign.EmployeeClient;
import org.beaconfire.application.repository.ApplicationWorkFlowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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
    private final S3Service s3Service;
    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.queue}")
    private String emailQueue;

    private static final List<ApplicationStatus> TERMINAL_STATUSES =
            Arrays.asList(ApplicationStatus.APPROVED, ApplicationStatus.REJECTED);


    // Employee Visa Status Management
    public ApplicationWorkFlow getEmployeeVisaStatus(String employeeId) {
        List<ApplicationWorkFlow> records = applicationWorkFlowRepository.findByEmployeeID(employeeId);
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
            List<DocumentDto> documents = null;

            Employee emp = getEmployee(record.getEmployeeID());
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

                if (emp.getPersonalDocument() != null) {
                    documents = emp.getPersonalDocument().stream()
                            .map(doc -> DocumentDto.builder()
                                    .path(doc.getPath())
                                    .title(doc.getTitle())
                                    .comment(doc.getComment())
                                    .createDate(doc.getCreateDate() != null
                                            ? toLocalDate(doc.getCreateDate())
                                            : null)
                                    .build())
                            .collect(Collectors.toList());
                }
            }

            return VisaStatusDto.builder()
                    .employeeId(record.getEmployeeID())
                    .name(name)
                    .workAuthorization(workAuth)
                    .expirationDate(expDate)
                    .daysLeft(days)
                    .documents(documents)
                    .applicationId(record.getId())
                    .applicationStatus(record.getStatus())
                    .action(getAction(ApplicationStatus.valueOf(record.getStatus())))
                    .build();
        }).collect(Collectors.toList());
    }

    public List<ApplicationTrackingDto> getApplicationTracking() {
        List<ApplicationWorkFlow> records = applicationWorkFlowRepository
                .findByStatusNotIn(TERMINAL_STATUSES);

        return records.stream().map(record -> {
            String name = null;

            Employee emp = getEmployee(record.getEmployeeID());
            if (emp != null) {
                name = emp.getFirstName() + " " + emp.getLastName();
            }

            return ApplicationTrackingDto.builder()
                    .id(record.getId())
                    .name(name)
                    .applicationType(record.getApplicationType())
                    .status(record.getStatus())
                    .lastModificationDate(record.getLastModificationDate())
                    .build();
        }).collect(Collectors.toList());
    }

    // application
    public ApplicationWorkFlow createApplication(String employeeId, String applicationType, ApplicationStatus status) {
        List<ApplicationWorkFlow> existing = applicationWorkFlowRepository.findByEmployeeID(employeeId);
        boolean hasActive = existing.stream()
                .filter(r -> r.getApplicationType().equals(applicationType))
                .anyMatch(r -> ApplicationStatus.valueOf(r.getStatus()) != ApplicationStatus.APPROVED && ApplicationStatus.valueOf(r.getStatus()) != ApplicationStatus.REJECTED);
        if (hasActive) {
            throw new RuntimeException("Employee already has an active " + applicationType + " application");
        }

        ApplicationWorkFlow workflow = new ApplicationWorkFlow();
        workflow.setEmployeeID(employeeId);
        workflow.setApplicationType(applicationType);
        workflow.setStatus(status.name());
        return applicationWorkFlowRepository.save(workflow);
    }

    public ApplicationWorkFlow updateApplication(Integer id, ApplicationStatus status, String comment) {
        ApplicationWorkFlow record = applicationWorkFlowRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        record.setStatus(status.name());
        if (comment != null) {
            record.setComment(comment);
        }
        return applicationWorkFlowRepository.save(record);
    }


    public ApiResponse<String> handleOptDocumentUpload(Integer applicationId, String employeeId, MultipartFile file) {
        ApplicationWorkFlow record = applicationWorkFlowRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (!"OPT".equals(record.getApplicationType())) {
            throw new RuntimeException("Application "
                    + applicationId
                    + " is not of type OPT, current type: "
                    + record.getApplicationType());
        }

        if (!record.getEmployeeID().equals(employeeId)) {
            throw new RuntimeException("Application does not belong to this employee");
        }

        // upload
        // TODO: change to Employee Service for upload
        String fileUrl = s3Service.uploadFile(file);

        // update
        ApplicationStatus nextStatus = getNextStatus(ApplicationStatus.valueOf(record.getStatus()));
        updateApplication(applicationId, nextStatus, null);

        // email
        try {
            Employee emp = getEmployee(employeeId);
            String email = (emp != null && emp.getEmail() != null) ? emp.getEmail() : "";

            EmailMessage emailMessage = new EmailMessage();
            emailMessage.setTo(email);
            emailMessage.setSubject("OPT Application Status Updated");
            emailMessage.setBody("Your OPT application status has been updated to: " + nextStatus.name());

            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writeValueAsString(emailMessage);
            rabbitTemplate.convertAndSend(emailQueue, json);
        } catch (Exception e) {
            log.error("Failed to send email notification", e);
        }

        return new ApiResponse<>("Document uploaded and status updated to " + nextStatus.name(),
                        null);
    }

    // helper
    private Employee getEmployee(String employeeId) {
        try {
            Employee emp = employeeClient.getEmployee(employeeId)
                    .getData().get("Employee");
            return emp;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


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

    private ApplicationStatus getNextStatus(ApplicationStatus current) {
        switch (current) {
            case PENDING_I20:
                return ApplicationStatus.PENDING_RECEIPT;
            case PENDING_RECEIPT:
                return ApplicationStatus.PENDING_EAD;
            case PENDING_EAD:
                return ApplicationStatus.PENDING_REVIEW;
            default:
                throw new RuntimeException("Cannot advance from status: " + current.name());
        }
    }
}