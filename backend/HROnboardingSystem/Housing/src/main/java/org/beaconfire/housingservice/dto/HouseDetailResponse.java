package org.beaconfire.housingservice.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HouseDetailResponse {

    private Integer houseId;

    private String address;

    private Integer maxOccupant;

    private String landlordFullName;

    private String landlordPhone;

    private String landlordEmail;

    private List<FacilityResponse> facilities;

    private String userId;

    private List<ResidentResponse> residents;
}