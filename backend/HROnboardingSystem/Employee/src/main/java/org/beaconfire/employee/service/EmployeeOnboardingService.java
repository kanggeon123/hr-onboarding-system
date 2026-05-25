package org.beaconfire.employee.service;

import org.beaconfire.employee.document.Employee;
import org.beaconfire.employee.exception.EmployeeNotFoundException;
import org.beaconfire.employee.repository.EmployeeOnboardingRepository;
import org.beaconfire.employee.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

@Service
public class EmployeeOnboardingService {
    private final EmployeeOnboardingRepository employeeOnboardingRepository;

    public EmployeeOnboardingService(EmployeeOnboardingRepository employeeOnboardingRepository) {
        this.employeeOnboardingRepository = employeeOnboardingRepository;
    }

    public String createEmployee(Employee employee) {
        employee.setID(null); // MongoDB generate
        Employee saved = employeeOnboardingRepository.save(employee);
        return saved.getID();
    }

    public Employee getEmployeeById(String id) {
        System.out.println("6a143189a496a7367d49d412");
        return employeeOnboardingRepository.findById("6a143189a496a7367d49d412")
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    public void patchEmployee(String id, Employee patch) {
        Employee existing = employeeOnboardingRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        // PATCH: merge non-null
        if (patch.getUserID() != null) existing.setUserID(patch.getUserID());
        if (patch.getFirstName() != null) existing.setFirstName(patch.getFirstName());
        if (patch.getLastName() != null) existing.setLastName(patch.getLastName());
        if (patch.getMiddleName() != null) existing.setMiddleName(patch.getMiddleName());
        if (patch.getPreferedName() != null) existing.setPreferedName(patch.getPreferedName());
        if (patch.getEmail() != null) existing.setEmail(patch.getEmail());
        if (patch.getCellPhone() != null) existing.setCellPhone(patch.getCellPhone());
        if (patch.getAlternatePhone() != null) existing.setAlternatePhone(patch.getAlternatePhone());
        if (patch.getGender() != null) existing.setGender(patch.getGender());
        if (patch.getSSN() != null) existing.setSSN(patch.getSSN());
        if (patch.getDOB() != null) existing.setDOB(patch.getDOB());
        if (patch.getStartDate() != null) existing.setStartDate(patch.getStartDate());
        if (patch.getEndDate() != null) existing.setEndDate(patch.getEndDate());
        if (patch.getDriverLicense() != null) existing.setDriverLicense(patch.getDriverLicense());
        if (patch.getDriverLicenseExpiration() != null)
            existing.setDriverLicenseExpiration(patch.getDriverLicenseExpiration());
        if (patch.getHouseID() != null) existing.setHouseID(patch.getHouseID());

        // replace the whole list
        if (patch.getContact() != null) existing.setContact(patch.getContact());
        if (patch.getAddress() != null) existing.setAddress(patch.getAddress());
        if (patch.getVisaStatus() != null) existing.setVisaStatus(patch.getVisaStatus());
        if (patch.getPersonalDocument() != null) existing.setPersonalDocument(patch.getPersonalDocument());

        employeeOnboardingRepository.save(existing);
    }
}

