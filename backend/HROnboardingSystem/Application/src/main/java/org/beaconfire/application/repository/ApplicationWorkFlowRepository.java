package org.beaconfire.application.repository;

import org.beaconfire.application.entity.ApplicationStatus;
import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationWorkFlowRepository extends JpaRepository<ApplicationWorkFlow, Integer> {

    // Employee Visa Status Management
    List<ApplicationWorkFlow> findByEmployeeId(String employeeId);

    // HR Visa Status Management
    @Query("SELECT a FROM ApplicationWorkFlow a WHERE a.applicationType = :type AND a.id = (SELECT MAX(a2.id) FROM ApplicationWorkFlow a2 WHERE a2.employeeId = a.employeeId AND a2.applicationType = :type)")
    List<ApplicationWorkFlow> findLatestByTypePerEmployee(@Param("type") String type);

    //
    List<ApplicationWorkFlow> findByStatusNotIn(List<ApplicationStatus> statuses);


}
import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplicationWorkFlowRepository extends JpaRepository<ApplicationWorkFlow, Integer> {
    Optional<ApplicationWorkFlow> findByEmployeeID(String employeeID);
}
