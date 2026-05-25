package org.beaconfire.housingservice.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityReportDetailResponse {

    private Integer detailId;

    private String employeeId;

    private String comment;

    private LocalDateTime commentDate;
}