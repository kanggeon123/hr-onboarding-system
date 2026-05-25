package org.beaconfire.application.repository;

import org.beaconfire.application.entity.ApplicationStatus;
import org.beaconfire.application.entity.ApplicationWorkFlow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OnboardingApplicationWorkFlowRepository extends JpaRepository<ApplicationWorkFlow, Integer> {

    Optional<ApplicationWorkFlow> findByEmployeeID(String employeeID);

}
