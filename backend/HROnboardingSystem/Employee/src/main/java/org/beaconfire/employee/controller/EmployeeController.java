package org.beaconfire.employee.controller;

import org.beaconfire.employee.dto.EmployeeDocumentResponse;
import org.beaconfire.employee.dto.EmployeeProfileResponse;
import org.beaconfire.employee.dto.UpdateEmployeeProfileRequest;
import org.beaconfire.employee.service.EmployeeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/{userId}")
    public EmployeeProfileResponse getEmployeeByUserId(@PathVariable String userId) {
        return employeeService.getEmployeeProfile(userId);
    }

    @PutMapping("/{userId}")
    public EmployeeProfileResponse updateEmployeeProfile(
            @PathVariable String userId,
            @RequestBody UpdateEmployeeProfileRequest request) {
        return employeeService.updateEmployeeProfile(userId, request);
    }

    @GetMapping("/employee/{employeeId}")
    public EmployeeProfileResponse getEmployeeById(@PathVariable String employeeId) {
        return employeeService.getEmployeeProfileById(employeeId);
    }

    @GetMapping("/{userId}/documents")
    public List<EmployeeDocumentResponse> getEmployeeDocuments(@PathVariable String userId) {
        return employeeService.getEmployeeDocuments(userId);
    }
}
