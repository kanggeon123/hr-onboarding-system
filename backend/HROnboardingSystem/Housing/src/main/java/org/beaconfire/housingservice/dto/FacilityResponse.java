package org.beaconfire.housingservice.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityResponse {

    private Long facilityId;

    private String type;

    private String description;

    private Integer quantity;
}