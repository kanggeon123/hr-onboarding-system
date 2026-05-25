package org.beaconfire.housingservice.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HouseListResponse {

    private Integer houseId;

    private String address;

    private Integer maxOccupant;

    private String landlordFullName;

    private String landlordPhone;

    private String landlordEmail;
}