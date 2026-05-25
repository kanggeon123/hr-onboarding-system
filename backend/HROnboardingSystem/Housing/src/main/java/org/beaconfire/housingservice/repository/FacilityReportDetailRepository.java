package org.beaconfire.housingservice.repository;

import org.beaconfire.housingservice.entity.FacilityReportDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FacilityReportDetailRepository extends JpaRepository<FacilityReportDetail, Integer> {

    List<FacilityReportDetail> findByFacilityReportIdOrderByCreateDateAsc(Integer facilityReportId);
}