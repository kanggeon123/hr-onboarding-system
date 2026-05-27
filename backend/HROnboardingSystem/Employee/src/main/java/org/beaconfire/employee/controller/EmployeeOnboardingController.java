package org.beaconfire.employee.controller;

import org.beaconfire.employee.document.Employee;
import org.beaconfire.employee.document.PersonalDocumentDoc;
import org.beaconfire.employee.dto.ApiResponse;
import org.beaconfire.employee.service.EmployeeOnboardingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeOnboardingController {

    private final EmployeeOnboardingService employeeOnboardingService;

    public EmployeeOnboardingController(EmployeeOnboardingService employeeOnboardingService) {
        this.employeeOnboardingService = employeeOnboardingService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> create(@RequestBody Employee employee) {
        String id = employeeOnboardingService.createEmployee(employee);
        Map<String, String> data = new HashMap<>();
        data.put("employeeId", id);
        return ResponseEntity.ok(new ApiResponse<>("Employee created successfully", data));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Employee>>> getById(@PathVariable String id) {
        Employee employee = employeeOnboardingService.getEmployeeById(id);
        Map<String, Employee> data = new HashMap<>();
        data.put("Employee", employee);
        return ResponseEntity.ok(new ApiResponse<>("Employee retrieved successfully", data));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> patch(
            @PathVariable String id,
            @RequestBody Employee employee) {
        employeeOnboardingService.patchEmployee(id, employee);
        return ResponseEntity.ok(new ApiResponse<>("Employee updated successfully", null));
    }

    @GetMapping("/employeeId/{employeeId}")
    public Employee getEmployeeByEmployeeId(@PathVariable String employeeId) {
        return employeeOnboardingService.getEmployeeByEmployeeId(employeeId);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<Map<String, Employee>>> getByUserId(@PathVariable String userId) {
        Employee employee = employeeOnboardingService.getEmployeeByUserId(userId);
        Map<String, Employee> data = new HashMap<>();
        data.put("Employee", employee);
        return ResponseEntity.ok(new ApiResponse<>("Employee retrieved successfully", data));
    }

    @PostMapping("/{id}/document")
    public ResponseEntity<ApiResponse<Void>> addDocument(
            @PathVariable String id,
            @RequestBody PersonalDocumentDoc document) {
        employeeOnboardingService.addDocument(id, document);
        return ResponseEntity.ok(new ApiResponse<>("Document added successfully", null));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Employee>>> getAll() {
        List<Employee> employees = employeeOnboardingService.getAllEmployees();
        return ResponseEntity.ok(new ApiResponse<>("All employees retrieved", employees));
    }
}
