package org.beaconfire.housingservice.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityReportResponse {

    private Long reportId;

    private Long facilityId;

    private String facilityType;

    private String employeeId;

    private String title;

    private String description;

    private LocalDateTime createDate;

    private String status;

    private List<FacilityReportDetailResponse> comments;
}