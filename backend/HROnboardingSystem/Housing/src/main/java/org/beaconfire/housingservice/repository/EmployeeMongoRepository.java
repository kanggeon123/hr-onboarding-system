package org.beaconfire.housingservice.repository;

import org.beaconfire.housingservice.document.EmployeeDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EmployeeMongoRepository extends MongoRepository<EmployeeDocument, String> {

    Optional<EmployeeDocument> findByUserId(String userId);
}
