package org.beaconfire.employee.repository;

import org.beaconfire.employee.document.Employee;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeOnboardingRepository extends MongoRepository<Employee, String> {

    // Optional<Employee> findEmplyeeByUserId(String userId);
    Optional<Employee> findByUserId(String userId);

    List<Employee> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrPreferredNameContainingIgnoreCase(
            String firstName, String lastName, String preferredName
    );
}
