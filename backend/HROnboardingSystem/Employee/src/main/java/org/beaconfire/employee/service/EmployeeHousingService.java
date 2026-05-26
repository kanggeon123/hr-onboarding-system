package org.beaconfire.employee.service;

import org.beaconfire.employee.document.Employee;
import org.beaconfire.employee.document.PersonalDocumentDoc;
import org.beaconfire.employee.dto.EmployeeDocumentResponse;
import org.beaconfire.employee.dto.RoommateResponse;
import org.beaconfire.employee.repository.EmployeeHousingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeHousingService {
    private final EmployeeHousingRepository employeeHousingRepository;
    private final S3Service s3Service;

    public EmployeeHousingService(
            EmployeeHousingRepository employeeHousingRepository,
            S3Service s3Service
    ) {
        this.employeeHousingRepository = employeeHousingRepository;
        this.s3Service = s3Service;
    }

    public List<Employee> getAllEmployees() {
        return employeeHousingRepository.findAll();
    }

    public Employee getEmployeeById(String id) {
        return employeeHousingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    public Employee createEmployee(Employee employee) {
        return employeeHousingRepository.save(employee);
    }

    public Employee updateEmployee(String id, Employee employee) {
        Employee existingEmployee = getEmployeeById(id);

        existingEmployee.setUserID(employee.getUserID());
        existingEmployee.setHouseID(employee.getHouseID());
        existingEmployee.setFirstName(employee.getFirstName());
        existingEmployee.setLastName(employee.getLastName());
        existingEmployee.setMiddleName(employee.getMiddleName());
        existingEmployee.setPreferredName(employee.getPreferredName());
        existingEmployee.setEmail(employee.getEmail());
        existingEmployee.setCellPhone(employee.getCellPhone());
        existingEmployee.setAlternatePhone(employee.getAlternatePhone());
        existingEmployee.setGender(employee.getGender());
        existingEmployee.setSSN(employee.getSSN());
        existingEmployee.setDOB(employee.getDOB());
        existingEmployee.setStartDate(employee.getStartDate());
        existingEmployee.setEndDate(employee.getEndDate());
        existingEmployee.setDriverLicense(employee.getDriverLicense());
        existingEmployee.setDriverLicenseExpiration(employee.getDriverLicenseExpiration());

        return employeeHousingRepository.save(existingEmployee);
    }

    public void deleteEmployee(String id) {
        employeeHousingRepository.deleteById(id);
    }

    public List<RoommateResponse> getEmployeesByHouseId(Long houseId) {
        return employeeHousingRepository.findByHouseId(String.valueOf(houseId))
                .stream()
                .map(this::mapToRoommateResponse)
                .collect(Collectors.toList());
    }

    public List<RoommateResponse> getRoommates(String employeeId) {
        Employee employee = getEmployeeById(employeeId);

        if (employee.getHouseID() == null) {
            return java.util.Collections.emptyList();
        }

        return employeeHousingRepository.findByHouseIdAndIdNot(employee.getHouseID(), employeeId)
                .stream()
                .map(this::mapToRoommateResponse)
                .collect(Collectors.toList());
    }

    public List<Employee> searchEmployees(String keyword) {
        return employeeHousingRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrPreferredNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        keyword,
                        keyword,
                        keyword,
                        keyword
                );
    }

    public List<EmployeeDocumentResponse> getEmployeeDocuments(String employeeId) {
        Employee employee = getEmployeeById(employeeId);

        if (employee.getPersonalDocument() == null) {
            return java.util.Collections.emptyList();
        }

        return employee.getPersonalDocument()
                .stream()
                .map(this::mapToEmployeeDocumentResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    private EmployeeDocumentResponse mapToEmployeeDocumentResponse(PersonalDocumentDoc document) {
        String previewUrl = s3Service.generatePreviewURL(document.getPath());
        String downloadUrl = s3Service.generateDownloadURL(document.getPath(), document.getTitle());

        return new EmployeeDocumentResponse(
                document.getID(),
                document.getTitle(),
                document.getComment(),
                previewUrl,
                downloadUrl,
                document.getCreateDate()
        );
    }

    private RoommateResponse mapToRoommateResponse(Employee employee) {
        return new RoommateResponse(
                employee.getID(),
                employee.getUserID(),
                employee.getHouseID(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getPreferredName(),
                employee.getEmail(),
                employee.getCellPhone()
        );
    }

    public RoommateResponse assignEmployeeToHouse(String employeeId, Long houseId) {
        Employee employee = getEmployeeById(employeeId);

        employee.setHouseId(houseId);

        Employee savedEmployee = employeeHousingRepository.save(employee);

        return mapToRoommateResponse(savedEmployee);
    }
}
