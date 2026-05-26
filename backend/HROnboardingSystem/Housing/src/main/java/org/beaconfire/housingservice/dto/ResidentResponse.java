package org.beaconfire.housingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResidentResponse {

    private String id;

    private String firstName;

    private String lastName;

    private String preferredName;

    private String cellPhone;

    private String email;
}
