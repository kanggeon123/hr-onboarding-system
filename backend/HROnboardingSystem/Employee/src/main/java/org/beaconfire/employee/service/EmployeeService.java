package org.beaconfire.employee.service;

import org.beaconfire.employee.document.Employee;
import org.beaconfire.employee.document.PersonalDocumentDoc;
import org.beaconfire.employee.document.VisaStatusDoc;
import org.beaconfire.employee.dto.EmployeeDocumentResponse;
import org.beaconfire.employee.dto.EmployeeProfileResponse;
import org.beaconfire.employee.dto.EmployeeSummaryResponse;
import org.beaconfire.employee.dto.UpdateEmployeeProfileRequest;
import org.beaconfire.employee.exception.EmployeeNotFoundException;
import org.beaconfire.employee.repository.EmployeeOnboardingRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    private final EmployeeOnboardingRepository employeeRepository;
    private final EmployeeOnboardingRepository employeeOnboardingRepository;
    private final S3Service s3Service;

    public EmployeeService(EmployeeOnboardingRepository employeeRepository, EmployeeOnboardingRepository employeeOnboardingRepository, S3Service s3Service) {
        this.employeeRepository = employeeRepository;
        this.employeeOnboardingRepository = employeeOnboardingRepository;
        this.s3Service = s3Service;
    }

    // ─── Profile Operations ──────────────────────────────────────────────────

    public EmployeeProfileResponse getEmployeeProfile(String userId) {
        Employee emp = employeeOnboardingRepository.findEmplyeeByUserId(userId)
                .orElseThrow(() -> new EmployeeNotFoundException(userId));
        return mapToProfile(emp);
    }

    public EmployeeProfileResponse getEmployeeProfileById(String employeeId) {
        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));
        return mapToProfile(emp);
    }

    public EmployeeProfileResponse updateEmployeeProfile(String id, UpdateEmployeeProfileRequest request) {
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        if (request.getFirstName() != null) emp.setFirstName(request.getFirstName());
        if (request.getLastName() != null) emp.setLastName(request.getLastName());
        if (request.getMiddleName() != null) emp.setMiddleName(request.getMiddleName());
        if (request.getPreferredName() != null) emp.setPreferredName(request.getPreferredName());
        if (request.getEmail() != null) emp.setEmail(request.getEmail());
        if (request.getCellPhone() != null) emp.setCellPhone(request.getCellPhone());
        if (request.getAlternatePhone() != null) emp.setAlternatePhone(request.getAlternatePhone());
        if (request.getGender() != null) emp.setGender(request.getGender());
        if (request.getDateOfBirth() != null) emp.setDob(request.getDateOfBirth());
        if (request.getStartDate() != null) emp.setStartDate(request.getStartDate());
        if (request.getEndDate() != null) emp.setEndDate(request.getEndDate());
        if (request.getDriverLicense() != null) emp.setDriverLicense(request.getDriverLicense());
        if (request.getDriverLicenseExpiration() != null)
            emp.setDriverLicenseExpiration(request.getDriverLicenseExpiration());
        if (request.getHouseId() != null) emp.setHouseId(request.getHouseId());
        if (request.getContacts() != null) emp.setContact(request.getContacts());
        if (request.getAddresses() != null) emp.setAddress(request.getAddresses());
        if (request.getVisaStatuses() != null) emp.setVisaStatus(request.getVisaStatuses());

        Employee saved = employeeRepository.save(emp);
        return mapToProfile(saved);
    }

    // ─── HR Operations ───────────────────────────────────────────────────────

    public List<EmployeeSummaryResponse> getAllEmployees() {
        return employeeRepository.findAll(Sort.by(Sort.Direction.ASC, "FirstName"))
                .stream()
                .map(this::mapToSummary)
                .collect(Collectors.toList());
    }

    public List<EmployeeSummaryResponse> searchEmployees(String keyword) {
        return employeeRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrPreferredNameContainingIgnoreCase(
                        keyword, keyword, keyword)
                .stream()
                .map(this::mapToSummary)
                .collect(Collectors.toList());
    }

    // ─── Document Operations ─────────────────────────────────────────────────

    public List<EmployeeDocumentResponse> getEmployeeDocuments(String userId) {
        Employee emp = employeeRepository.findEmplyeeByUserId(userId)
                .orElseThrow(() -> new EmployeeNotFoundException(userId));

        List<PersonalDocumentDoc> docs = emp.getPersonalDocument();
        if (docs == null) return Collections.emptyList();

        return docs.stream()
                .map(this::mapToDocumentResponse)
                .collect(Collectors.toList());
    }

    // ─── Private Mappers ─────────────────────────────────────────────────────

    private EmployeeProfileResponse mapToProfile(Employee emp) {
        return new EmployeeProfileResponse(
                emp.getId(),
                emp.getUserId(),
                emp.getFirstName(),
                emp.getLastName(),
                emp.getMiddleName(),
                emp.getPreferredName(),
                emp.getEmail(),
                emp.getCellPhone(),
                emp.getAlternatePhone(),
                emp.getGender(),
                getLastFourDigits(emp.getSsn()),
                emp.getDob(),
                emp.getStartDate(),
                emp.getEndDate(),
                emp.getDriverLicense(),
                emp.getDriverLicenseExpiration(),
                emp.getHouseId(),
                getActiveVisaType(emp.getVisaStatus()),
                emp.getContact(),
                emp.getAddress(),
                emp.getVisaStatus(),
                emp.getPersonalDocument()
        );
    }

    private EmployeeSummaryResponse mapToSummary(Employee emp) {
        return new EmployeeSummaryResponse(
                emp.getId(),
                emp.getUserId(),
                buildLegalFullName(emp),
                emp.getPreferredName(),
                getLastFourDigits(emp.getSsn()),
                emp.getStartDate(),
                getActiveVisaType(emp.getVisaStatus())
        );
    }

    private EmployeeDocumentResponse mapToDocumentResponse(PersonalDocumentDoc doc) {
        // String previewUrl  = doc.getPath() != null ? s3Service.generatePreviewURL(doc.getPath())                  : null;
        // String downloadUrl = doc.getPath() != null ? s3Service.generateDownloadURL(doc.getPath(), doc.getTitle()) : null;

        return new EmployeeDocumentResponse(
                doc.getId(),
                doc.getTitle(),
                doc.getComment(),
                doc.getPath(),
                // previewUrl,
                // downloadUrl,
                doc.getCreateDate().toString()
        );
    }

    private String getActiveVisaType(List<VisaStatusDoc> visaList) {
        if (visaList == null) return null;
        return visaList.stream()
                .filter(v -> Boolean.TRUE.equals(v.getActiveFlag()))
                .map(VisaStatusDoc::getVisaType)
                .findFirst()
                .orElse(null);
    }

    private String getLastFourDigits(String ssn) {
        if (ssn == null || ssn.length() < 4) return null;
        return ssn.substring(ssn.length() - 4);
    }

    private String buildLegalFullName(Employee emp) {
        StringBuilder sb = new StringBuilder();
        if (emp.getFirstName() != null)                                    sb.append(emp.getFirstName()).append(" ");
        if (emp.getMiddleName() != null && !emp.getMiddleName().trim().isEmpty()) sb.append(emp.getMiddleName()).append(" ");
        if (emp.getLastName() != null)                                     sb.append(emp.getLastName());
        return sb.toString().trim();
    }
}
