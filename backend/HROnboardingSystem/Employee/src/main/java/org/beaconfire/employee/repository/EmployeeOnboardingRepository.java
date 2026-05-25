package org.beaconfire.employee.repository;

import org.beaconfire.employee.document.Employee;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeOnboardingRepository extends MongoRepository<Employee, String> {
    
}
