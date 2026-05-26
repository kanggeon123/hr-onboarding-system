package org.beaconfire.employee.controller;

import org.beaconfire.employee.document.Employee;
import org.beaconfire.employee.dto.EmployeeDocumentResponse;
import org.beaconfire.employee.dto.EmployeeHousingResponse;
import org.beaconfire.employee.dto.RoommateResponse;
import org.beaconfire.employee.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.beaconfire.employee.service.EmployeeHousingService;

import java.util.List;

/**
 * Endpoints specifically for the Housing service to call via Feign.
 * Uses MongoDB Employee documents (which include HouseID).
 */
@RestController
@RequestMapping("/employees/housing")
public class EmployeeHousingController {

    private final EmployeeService employeeService;
    private final EmployeeHousingService employeeHousingService;

    public EmployeeHousingController(EmployeeService employeeService,
                                     EmployeeHousingService employeeHousingService) {
        this.employeeService = employeeService;
        this.employeeHousingService = employeeHousingService;
    }

    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeHousingService.getAllEmployees());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Employee>> searchEmployees(@RequestParam String keyword) {
        return ResponseEntity.ok(employeeHousingService.searchEmployees(keyword));
    }

    @GetMapping("/{id}/documents")
    public ResponseEntity<List<EmployeeDocumentResponse>> getEmployeeDocuments(@PathVariable String id) {
        return ResponseEntity.ok(employeeHousingService.getEmployeeDocuments(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable String id) {
        return ResponseEntity.ok(employeeHousingService.getEmployeeById(id));
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<Employee> getEmployeeByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(employeeHousingService.getEmployeeByUserId(userId));
    }

    @PostMapping
    public ResponseEntity<Employee> createEmployee(@RequestBody Employee employee) {
        return ResponseEntity.ok(employeeHousingService.createEmployee(employee));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Employee> updateEmployee(
            @PathVariable String id,
            @RequestBody Employee employee
    ) {
        return ResponseEntity.ok(employeeHousingService.updateEmployee(id, employee));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable String id) {
        employeeHousingService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/house/{houseId}")
    public ResponseEntity<List<RoommateResponse>> getEmployeesByHouseId(
            @PathVariable Long houseId
    ) {
        return ResponseEntity.ok(employeeHousingService.getEmployeesByHouseId(houseId));
    }

    @GetMapping("/{employeeId}/roommates")
    public ResponseEntity<List<RoommateResponse>> getRoommates(
            @PathVariable String employeeId
    ) {
        return ResponseEntity.ok(employeeHousingService.getRoommates(employeeId));
    }

    @PatchMapping("/{employeeId}/house/{houseId}")
    public ResponseEntity<RoommateResponse> assignEmployeeToHouse(
            @PathVariable String employeeId,
            @PathVariable Long houseId
    ) {
        return ResponseEntity.ok(employeeHousingService.assignEmployeeToHouse(employeeId, houseId));
    }

    // @GetMapping("/housing/{employeeId}")
    // public EmployeeHousingResponse getEmployeeHousing(@PathVariable String employeeId) {
    //     Employee employee = employeeService.getEmployeeById(employeeId);
    //     return EmployeeHousingResponse.builder()
    //             .id(employee.getId())
    //             .houseId(Long.valueOf(employee.getHouseId()))
    //             .firstName(employee.getFirstName())
    //             .preferredName(employee.getPreferredName())
    //             .cellPhone(employee.getCellPhone())
    //             .build();
    // }
}
