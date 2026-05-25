package org.beaconfire.employee.controller;

import org.beaconfire.employee.document.Employee;
import org.beaconfire.employee.dto.EmployeeHousingResponse;
import org.beaconfire.employee.service.EmployeeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints specifically for the Housing service to call via Feign.
 * Uses MongoDB Employee documents (which include HouseID).
 */
@RestController
@RequestMapping("/employees")
public class EmployeeHousingController {

    private final EmployeeService employeeService;

    public EmployeeHousingController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * Find an employee's housing info by their userId (auth-service userId,
     * propagated by the Gateway as X-User-Id).
     *
     * @param employeeId auth-service userId (X-User-Id from Gateway)
     */
    @GetMapping("/housing/{employeeId}")
    public EmployeeHousingResponse getEmployeeHousing(@PathVariable String employeeId) {
        Employee employee = employeeService.getByUserId(employeeId);
        return new EmployeeHousingResponse(
                employee.getID(),
                employee.getHouseID(),
                employee.getFirstName(),
                employee.getPreferredName(),
                employee.getCellPhone()
        );
    }
}
