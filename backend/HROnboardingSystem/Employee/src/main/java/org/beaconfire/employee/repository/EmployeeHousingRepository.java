package org.beaconfire.employee.repository;

import org.beaconfire.employee.document.Employee;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EmployeeHousingRepository extends MongoRepository<Employee, String> {
    List<Employee> findByHouseId(String houseId);

    List<Employee> findByHouseIdAndIdNot(String houseId, String id);

    List<Employee> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrPreferredNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String firstName,
            String lastName,
            String preferredName,
            String email
    );
}
