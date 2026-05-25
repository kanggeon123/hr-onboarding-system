package org.beaconfire.employee.service;

import org.beaconfire.employee.dto.EmployeeDocumentResponse;
import org.beaconfire.employee.dto.EmployeeProfileResponse;
import org.beaconfire.employee.dto.EmployeeSummaryResponse;
import org.beaconfire.employee.dto.UpdateEmployeeProfileRequest;
import org.beaconfire.employee.entity.Employee;
import org.beaconfire.employee.entity.EmployeeDocument;
import org.beaconfire.employee.repository.EmployeeDocumentRepository;
import org.beaconfire.employee.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeService  {

    private final EmployeeRepository employeeRepository;
    private final EmployeeDocumentRepository employeeDocumentRepository;
    private final S3Service s3Service;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            EmployeeDocumentRepository employeeDocumentRepository,
            S3Service s3Service) {
        this.employeeRepository = employeeRepository;
        this.employeeDocumentRepository = employeeDocumentRepository;
        this.s3Service = s3Service;
    }

    public EmployeeProfileResponse getEmployeeId(Long id){
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new RuntimeException("Employee not found"));

        return mapToEmployeeProfileResponse(employee);
    }

    public EmployeeProfileResponse updateEmployeeProfile(Long id, UpdateEmployeeProfileRequest request){
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new RuntimeException("Employee not found"));

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setMiddleName(request.getMiddleName());
        employee.setPreferredName(request.getPreferredName());

        employee.setAvatarUrl(request.getAvatarUrl());

        employee.setDateOfBirth(request.getDateOfBirth());
        employee.setGender(request.getGender());

        employee.setPersonalEmail(request.getPersonalEmail());
        employee.setWorkEmail(request.getWorkEmail());

        employee.setCellPhone(request.getCellPhone());
        employee.setWorkPhone(request.getWorkPhone());

        employee.setWorkAuthorization(request.getWorkAuthorization());
        employee.setWorkAuthorizationStartDate(request.getWorkAuthorizationStartDate());
        employee.setWorkAuthorizationEndDate(request.getWorkAuthorizationEndDate());

        employee.setEmploymentStartDate(request.getEmploymentStartDate());
        employee.setEmploymentEndDate(request.getEmploymentEndDate());

        Employee saveEmployee = employeeRepository.save(employee);
        return mapToEmployeeProfileResponse(saveEmployee);
    }

    public List<EmployeeSummaryResponse> getAllEmployees() {
        return employeeRepository.findAllByOrderByUserIdAsc()
            .stream()
            .map(this::mapToEmployeeSummaryResponse)
            .collect(Collectors.toList());
    }

    public List<EmployeeSummaryResponse> searchEmployees(String keyword) {
        return employeeRepository
            .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrPreferredNameContainingIgnoreCase(
                keyword,
                keyword,
                keyword
            )
            .stream()
            .map(this::mapToEmployeeSummaryResponse)
            .collect(Collectors.toList());
    }

    public List<EmployeeDocumentResponse> getEmployeeDocuments(Long employeeId) {
        return employeeDocumentRepository.findByEmployeeIdOrderByCreatedDateDesc(employeeId)
            .stream()
            .map(this::mapToEmployeeDocumentResponse)
            .collect(Collectors.toList());
    }

    private EmployeeProfileResponse mapToEmployeeProfileResponse(Employee employee){
        return new EmployeeProfileResponse(
            employee.getId(),
            employee.getUserId(),
            employee.getFirstName(),
            employee.getLastName(),
            employee.getMiddleName(),
            employee.getPreferredName(),
            employee.getAvatarUrl(),
            employee.getDateOfBirth(),
            employee.getGender(),
            getLastFourDigits(employee.getSsn()),
            employee.getPersonalEmail(),
            employee.getWorkEmail(),
            employee.getCellPhone(),
            employee.getWorkPhone(),
            employee.getWorkAuthorization(),
            employee.getWorkAuthorizationStartDate(),
            employee.getWorkAuthorizationEndDate(),
            employee.getEmploymentStartDate(),
            employee.getEmploymentEndDate()
        );
    }

    private EmployeeSummaryResponse mapToEmployeeSummaryResponse(Employee employee){
        return new EmployeeSummaryResponse(
            employee.getId(),
            employee.getUserId(),
            buildLegalFullName(employee),
            employee.getPreferredName(),
            getLastFourDigits(employee.getSsn()),
            employee.getEmploymentStartDate(),
            employee.getWorkAuthorization()
        );
    }

    private EmployeeDocumentResponse mapToEmployeeDocumentResponse(EmployeeDocument document){
        String previewUrl = s3Service.generatePreviewURL(document.getS3Key());
        String downloadUrl = s3Service.generateDownloadURL(document.getS3Key(), document.getDocumentName());

        return new EmployeeDocumentResponse(
            document.getId(),
            document.getDocumentName(),
            document.getDocumentType(),
            previewUrl,
            downloadUrl,
            document.getCreatedDate()
        );
    }

    private String getLastFourDigits(String ssn){
        if(ssn == null || ssn.length() < 4){
            return null;
        }
        return ssn.substring(ssn.length() - 4);
    }

    private String buildLegalFullName(Employee employee){
        StringBuilder fullName = new StringBuilder();

        if(employee.getFirstName() != null){
            fullName.append(employee.getFirstName());
        }

        if(employee.getMiddleName() != null && !employee.getMiddleName().isEmpty()){
            fullName.append(employee.getMiddleName());
        }

        if(employee.getLastName() != null){
            fullName.append(employee.getLastName());
        }

        return fullName.toString().trim();
    }
}
