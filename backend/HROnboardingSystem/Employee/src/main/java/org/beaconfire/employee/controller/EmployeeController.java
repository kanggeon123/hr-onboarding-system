package org.beaconfire.employee.controller;

import org.beaconfire.employee.document.Employee;
import org.beaconfire.employee.dto.ApiResponse;
import org.beaconfire.employee.service.EmployeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> create(@RequestBody Employee employee) {
        String id = employeeService.createEmployee(employee);
        Map<String, String> data = new HashMap<>();
        data.put("employeeId", id);
        return ResponseEntity.ok(new ApiResponse<>("Employee created successfully", data));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Employee>>> getById(@PathVariable String id) {
        Employee employee = employeeService.getEmployeeById(id);
        Map<String, Employee> data = new HashMap<>();
        data.put("Employee", employee);
        return ResponseEntity.ok(new ApiResponse<>("Employee retrieved successfully", data));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> patch(
            @PathVariable String id,
            @RequestBody Employee employee) {
        employeeService.patchEmployee(id, employee);
        return ResponseEntity.ok(new ApiResponse<>("Employee updated successfully", null));
    }
}
