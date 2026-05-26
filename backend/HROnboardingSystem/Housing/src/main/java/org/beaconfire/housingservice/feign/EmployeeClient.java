package org.beaconfire.housingservice.feign;

import org.beaconfire.housingservice.document.Employee;
import org.beaconfire.housingservice.document.PersonalDocumentDoc;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "Employee")
public interface EmployeeClient {

    @GetMapping("/employees/housing/users/{userId}")
    ResponseEntity<Employee> getEmployeeByUserId(@PathVariable String userId);
}
