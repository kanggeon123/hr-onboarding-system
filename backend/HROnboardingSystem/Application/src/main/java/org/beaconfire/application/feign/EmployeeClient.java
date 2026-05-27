package org.beaconfire.application.feign;

import org.beaconfire.application.document.Employee;
import org.beaconfire.application.document.PersonalDocumentDoc;
import org.beaconfire.application.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(name = "Employee")
public interface EmployeeClient {

    @PostMapping("/api/employees")
    ApiResponse<Map<String, String>> createEmployee(@RequestBody Employee employee);

    @GetMapping("/api/employees/{id}")
    ApiResponse<Map<String, Employee>> getEmployee(@PathVariable("id") String id);

    @GetMapping("/api/employees/employeeId/{employeeId}")
    Employee getEmployeeByEmployeeId(@PathVariable("employeeId") String employeeId);

    @PostMapping("/api/employees/{id}/document")
    ApiResponse<Void> addDocument(@PathVariable("id") String id, @RequestBody PersonalDocumentDoc document);

    @GetMapping("/api/employees")
    ApiResponse<List<Employee>> getAllEmployees();
}
