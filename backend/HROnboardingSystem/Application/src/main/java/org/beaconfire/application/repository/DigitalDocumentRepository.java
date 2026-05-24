package org.beaconfire.application.repository;

import org.beaconfire.application.entity.DigitalDocument;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DigitalDocumentRepository extends JpaRepository<DigitalDocument, Integer> {
}
