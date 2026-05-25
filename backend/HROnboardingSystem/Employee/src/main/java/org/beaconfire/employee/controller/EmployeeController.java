package org.beaconfire.employee.controller;

import org.beaconfire.employee.dto.EmployeeDocumentResponse;
import org.beaconfire.employee.dto.EmployeeProfileResponse;
import org.beaconfire.employee.dto.UpdateEmployeeProfileRequest;
import org.beaconfire.employee.entity.Employee;
import org.beaconfire.employee.service.EmployeeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @PutMapping("/{id}")
    public EmployeeProfileResponse updateEmployeeProfile(
            @PathVariable Long id,
            @RequestBody UpdateEmployeeProfileRequest request
    ){
        return employeeService.updateEmployeeProfile(id, request);
    }

    @GetMapping("/{id}/documents")
    public List<EmployeeDocumentResponse> getEmployeeDocuments(@PathVariable Long id){
        return employeeService.getEmployeeDocuments(id);
    }
}
