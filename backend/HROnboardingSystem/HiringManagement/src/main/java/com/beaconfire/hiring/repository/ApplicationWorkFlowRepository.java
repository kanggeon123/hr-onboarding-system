package com.beaconfire.hiring.repository;

import com.beaconfire.hiring.entity.ApplicationWorkFlow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationWorkFlowRepository extends JpaRepository<ApplicationWorkFlow, Integer> {

    /** Returns every workflow record in the given status (e.g. "PENDING"). */
    List<ApplicationWorkFlow> findByStatus(String status);

    /** Returns the single active PENDING application for an employee, if one exists. */
    Optional<ApplicationWorkFlow> findByEmployeeIDAndStatus(String employeeID, String status);
}
