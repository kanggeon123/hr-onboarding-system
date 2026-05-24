package org.beaconfire.employee.repository;

import org.beaconfire.employee.entity.EmployeeDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeDocumentRepository extends JpaRepository<EmployeeDocument, Long> {

    List<EmployeeDocument> findByEmployeeIdOrderByCreatedDateDesc(Long employeeId);
}
