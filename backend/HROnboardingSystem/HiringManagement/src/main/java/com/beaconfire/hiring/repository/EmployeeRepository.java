package com.beaconfire.hiring.repository;

import com.beaconfire.hiring.document.Employee;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends MongoRepository<Employee, String> {
    // findById(String id) is inherited from MongoRepository and maps to Employee._id
}
