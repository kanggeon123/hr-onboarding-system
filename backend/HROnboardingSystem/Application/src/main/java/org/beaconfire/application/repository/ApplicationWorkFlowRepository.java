package org.beaconfire.application.repository;

import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplicationWorkFlowRepository extends JpaRepository<ApplicationWorkFlow, Integer> {
    Optional<ApplicationWorkFlow> findByEmployeeID(String employeeID);
}
