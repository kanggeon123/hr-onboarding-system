package org.beaconfire.housingservice.repository;

import org.beaconfire.housingservice.entity.FacilityReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilityReportRepository extends JpaRepository<FacilityReport, Long> {

    Page<FacilityReport> findByFacilityHouseIdOrderByCreateDateDesc(Long houseId, Pageable pageable);
}