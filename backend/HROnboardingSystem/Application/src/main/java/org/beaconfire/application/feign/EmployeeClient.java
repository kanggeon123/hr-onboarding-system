package org.beaconfire.application.feign;

import org.beaconfire.application.document.Employee;
import org.beaconfire.application.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "Employee")
public interface EmployeeClient {

    @PostMapping("/api/employees")
    ApiResponse<Map<String, String>> createEmployee(@RequestBody Employee employee);

    @GetMapping("/api/employees/{id}")
    ApiResponse<Map<String, Employee>> getEmployee(@PathVariable("id") String id);
}
