package org.beaconfire.housingservice.client;

import org.beaconfire.housingservice.dto.EmployeeHousingDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// @FeignClient(name = "Employee")
// public interface EmployeeClient {
//
//     @GetMapping("/employees/housing/{employeeId}")
//     EmployeeHousingDto getEmployeeHousing(@PathVariable("employeeId") String employeeId);
// }
