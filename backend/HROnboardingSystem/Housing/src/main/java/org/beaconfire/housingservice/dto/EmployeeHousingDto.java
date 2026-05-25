package org.beaconfire.housingservice.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Mirrors EmployeeHousingResponse from the Employee service.
 * Used by the Housing service after calling the Employee Feign client.
 */
@Getter
@Setter
@NoArgsConstructor
public class EmployeeHousingDto {

    private String userId;

    /** House ID assigned by HR; null if not yet assigned */
    private String houseId;

    private String firstName;
    private String preferredName;
    private String cellPhone;
}
