package org.beaconfire.employee.service;

import org.beaconfire.employee.document.Employee;
import org.beaconfire.employee.document.PersonalDocumentDoc;
import org.beaconfire.employee.exception.EmployeeNotFoundException;
import org.beaconfire.employee.repository.EmployeeOnboardingRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EmployeeOnboardingService {
    private final EmployeeOnboardingRepository employeeOnboardingRepository;

    public EmployeeOnboardingService(EmployeeOnboardingRepository employeeOnboardingRepository) {
        this.employeeOnboardingRepository = employeeOnboardingRepository;
    }

    public String createEmployee(Employee employee) {
        employee.setId(null); // MongoDB generate
        Employee saved = employeeOnboardingRepository.save(employee);
        return saved.getId();
    }

    public Employee getEmployeeById(String id) {
        return employeeOnboardingRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    public void patchEmployee(String id, Employee patch) {
        Employee existing = employeeOnboardingRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        // PATCH: merge non-null
        if (patch.getUserId() != null) existing.setUserId(patch.getUserId());
        if (patch.getFirstName() != null) existing.setFirstName(patch.getFirstName());
        if (patch.getLastName() != null) existing.setLastName(patch.getLastName());
        if (patch.getMiddleName() != null) existing.setMiddleName(patch.getMiddleName());
        if (patch.getPreferredName() != null) existing.setPreferredName(patch.getPreferredName());
        if (patch.getEmail() != null) existing.setEmail(patch.getEmail());
        if (patch.getCellPhone() != null) existing.setCellPhone(patch.getCellPhone());
        if (patch.getAlternatePhone() != null) existing.setAlternatePhone(patch.getAlternatePhone());
        if (patch.getGender() != null) existing.setGender(patch.getGender());
        if (patch.getSsn() != null) existing.setSsn(patch.getSsn());
        if (patch.getDob() != null) existing.setDob(patch.getDob());
        if (patch.getStartDate() != null) existing.setStartDate(patch.getStartDate());
        if (patch.getEndDate() != null) existing.setEndDate(patch.getEndDate());
        if (patch.getDriverLicense() != null) existing.setDriverLicense(patch.getDriverLicense());
        if (patch.getDriverLicenseExpiration() != null)
            existing.setDriverLicenseExpiration(patch.getDriverLicenseExpiration());
        if (patch.getHouseId() != null) existing.setHouseId(patch.getHouseId());

        // replace the whole list
        if (patch.getContact() != null) existing.setContact(patch.getContact());
        if (patch.getAddress() != null) existing.setAddress(patch.getAddress());
        if (patch.getVisaStatus() != null) existing.setVisaStatus(patch.getVisaStatus());
        if (patch.getPersonalDocument() != null) existing.setPersonalDocument(patch.getPersonalDocument());

        employeeOnboardingRepository.save(existing);
    }


    public Employee getEmployeeByEmployeeId(String employeeId) {
        return employeeOnboardingRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found for employeeId: " + employeeId));
    }

    public Employee getEmployeeByUserId(String userId) {
        return employeeOnboardingRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Employee not found for userId: " + userId));
    }

    public void addDocument(String employeeId, PersonalDocumentDoc document) {
        Employee employee = employeeOnboardingRepository.findById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        if (employee.getPersonalDocument() == null) {
            employee.setPersonalDocument(new ArrayList<>());
        }
        employee.getPersonalDocument().add(document);
        employeeOnboardingRepository.save(employee);
    }

    public List<Employee> getAllEmployees() {
        return employeeOnboardingRepository.findAll();
    }
}

