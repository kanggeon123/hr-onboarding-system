package org.beaconfire.application.service;

import org.beaconfire.application.dto.ApiResponse;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.beaconfire.application.document.Employee;
import org.beaconfire.application.document.PersonalDocumentDoc;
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

    private static final List<String> TERMINAL_STATUSES =
            Arrays.asList(
                    ApplicationStatus.APPROVED.name(),
                    ApplicationStatus.REJECTED.name(),
                    ApplicationStatus.REJECTED_I20.name(),
                    ApplicationStatus.REJECTED_RECEIPT.name(),
                    ApplicationStatus.REJECTED_EAD.name());

    // Employee Visa Status Management
    public ApplicationWorkFlow getEmployeeLatestVisaStatus(String employeeId) {
        List<ApplicationWorkFlow> records = applicationWorkFlowRepository.findByEmployeeId(employeeId);
        if (records.isEmpty()) {
            return null;
        }
        return records.get(records.size() - 1);
    }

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
        List<Employee> allEmployees = getAllEmployees();

        return allEmployees.stream().map(emp -> {
            String name = emp.getFirstName() + " " + emp.getLastName();
            String workAuth = null;
            LocalDate expDate = null;
            Long days = null;
            List<DocumentDto> documents = null;
            Integer applicationId = null;
            String applicationStatus = null;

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

            List<ApplicationWorkFlow> workflows = applicationWorkFlowRepository.findByEmployeeId(emp.getId());
            if (!workflows.isEmpty()) {
                ApplicationWorkFlow workflow = workflows.get(workflows.size() - 1);
                applicationId = workflow.getId();
                applicationStatus = workflow.getStatus();
            }

            return VisaStatusDto.builder()
                    .employeeId(emp.getId())
                    .name(name)
                    .workAuthorization(workAuth)
                    .expirationDate(expDate)
                    .daysLeft(days)
                    .documents(documents)
                    .applicationId(applicationId)
                    .applicationStatus(applicationStatus)
                    .action(applicationStatus)
                    .build();
        }).collect(Collectors.toList());
    }

    public List<ApplicationTrackingDto> getApplicationTracking() {
        List<ApplicationWorkFlow> records = applicationWorkFlowRepository
                .findByStatusNotIn(TERMINAL_STATUSES);

        return records.stream().map(record -> {
            String name = null;

            Employee emp = getEmployee(record.getEmployeeId());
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
        List<ApplicationWorkFlow> existing = applicationWorkFlowRepository.findByEmployeeId(employeeId);
        boolean hasActive = existing.stream()
                .filter(r -> r.getApplicationType().equals(applicationType))
                .anyMatch(r -> ApplicationStatus.valueOf(r.getStatus()) != ApplicationStatus.APPROVED);
        if (hasActive) {
            throw new RuntimeException("Employee already has an active " + applicationType + " application");
        }

        ApplicationWorkFlow workflow = new ApplicationWorkFlow();
        workflow.setEmployeeId(employeeId);
        workflow.setApplicationType(applicationType);
        workflow.setStatus(status.name());
        workflow.setLastModificationDate(LocalDateTime.now());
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

        if (!record.getEmployeeId().equals(employeeId)) {
            throw new RuntimeException("Application does not belong to this employee");
        }

        // upload
        // TODO: change to Employee Service for upload
        String fileUrl = s3Service.uploadFile(file);
        PersonalDocumentDoc doc = new PersonalDocumentDoc();
        doc.setPath(fileUrl);
        doc.setTitle(file.getOriginalFilename());
        doc.setCreateDate(new Date());
        employeeClient.addDocument(employeeId, doc);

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
            emailMessage.setBody("Your document has been received. Status: "
                    + nextStatus.name()
                    + "\nNext step: "
                    + getNextStepDescription(nextStatus));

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
    /** All employees from the Employee service; empty when the service is down or returns nothing. */
    private List<Employee> getAllEmployees() {
        try {
            ApiResponse<List<Employee>> response = employeeClient.getAllEmployees();
            if (response == null || response.getData() == null) {
                return java.util.Collections.emptyList();
            }
            return response.getData();
        } catch (Exception e) {
            log.error("Failed to fetch employees from Employee service", e);
            return java.util.Collections.emptyList();
        }
    }

    private Employee getEmployee(String employeeId) {
        try {
            return employeeClient.getEmployeeByEmployeeId(employeeId);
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
            case REJECTED_I20:
            case REJECTED_RECEIPT:
            case REJECTED_EAD:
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
            case REJECTED_I20:
                return ApplicationStatus.PENDING_RECEIPT;
            case PENDING_RECEIPT:
            case REJECTED_RECEIPT:
                return ApplicationStatus.PENDING_EAD;
            case PENDING_EAD:
            case REJECTED_EAD:
                return ApplicationStatus.PENDING_REVIEW;
            default:
                return current;
        }
    }

    private String getNextStepDescription(ApplicationStatus status) {
        switch (status) {
            case PENDING_RECEIPT:
                return "Please wait for HR to review your OPT Receipt.";
            case PENDING_EAD:
                return "Please wait for HR to review your OPT EAD.";
            case PENDING_REVIEW:
                return "Please wait for HR to complete the final review.";
            default:
                return "Please check your application portal for next steps.";
        }
    }
}