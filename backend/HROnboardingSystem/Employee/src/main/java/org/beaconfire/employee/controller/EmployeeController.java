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

    @GetMapping("/{id}")
    public EmployeeProfileResponse getEmployeeByUserId(@PathVariable String userId) {
        return employeeService.getEmployeeProfile(userId);
    }

    @PutMapping("/{id}")
    public EmployeeProfileResponse updateEmployeeProfile(
            @PathVariable String id,
            @RequestBody UpdateEmployeeProfileRequest request) {
        return employeeService.updateEmployeeProfile(id, request);
    }

    @GetMapping("/{id}/documents")
    public List<EmployeeDocumentResponse> getEmployeeDocuments(@PathVariable String id) {
        return employeeService.getEmployeeDocuments(id);
    }
}
