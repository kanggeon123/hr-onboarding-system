package org.beaconfire.email.repo;

import org.beaconfire.email.entity.EmailLog;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EmailLogRepository extends MongoRepository<EmailLog, String> {
}