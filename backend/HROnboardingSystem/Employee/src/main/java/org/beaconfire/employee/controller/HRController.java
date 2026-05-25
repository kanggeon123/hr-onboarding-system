package org.beaconfire.employee.controller;

import org.beaconfire.employee.dto.EmployeeProfileResponse;
import org.beaconfire.employee.dto.EmployeeSummaryResponse;
import org.beaconfire.employee.service.EmployeeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hr/employees")
public class HRController {

    private final EmployeeService employeeService;

    public HRController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public List<EmployeeSummaryResponse> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    @GetMapping("/search")
    public List<EmployeeSummaryResponse> searchEmployees(@RequestParam String keyword) {
        return employeeService.searchEmployees(keyword);
    }

    @GetMapping("/{id}")
    public EmployeeProfileResponse getEmployeeDetail(@PathVariable String id) {
        return employeeService.getEmployeeProfile(id);
    }
}
