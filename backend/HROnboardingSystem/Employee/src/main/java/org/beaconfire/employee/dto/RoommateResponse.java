package org.beaconfire.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RoommateResponse {
    private String id;
    private String userId;
    private String houseId;
    private String firstName;
    private String lastName;
    private String preferredName;
    private String email;
    private String cellPhone;

}



