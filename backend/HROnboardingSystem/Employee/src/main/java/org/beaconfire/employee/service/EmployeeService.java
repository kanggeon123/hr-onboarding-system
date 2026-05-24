package org.beaconfire.employee.service;

import org.beaconfire.employee.dto.EmployeeProfileResponse;
import org.beaconfire.employee.entity.Employee;
import org.beaconfire.employee.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService  {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public EmployeeProfileResponse getEmployeeId(Long id){
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new RuntimeException("Employee not found"));

        return mapToEmployeeProfileResponse(employee);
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

    private String getLastFourDigits(String ssn){
        if(ssn == null || ssn.length() < 4){
            return null;
        }
        return ssn.substring(ssn.length() - 4);
    }
}
