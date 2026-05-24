package org.beaconfire.employee.controller;

import org.beaconfire.employee.dto.EmployeeProfileResponse;
import org.beaconfire.employee.entity.Employee;
import org.beaconfire.employee.service.EmployeeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    public final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/{id}")
    public EmployeeProfileResponse getEmployeeById(@PathVariable Long id){
        return employeeService.getEmployeeId(id);
    }
}
