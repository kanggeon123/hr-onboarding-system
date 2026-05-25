package org.beaconfire.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Lightweight employee projection specifically for the Housing service.
 * Intentionally separate from EmployeeProfileResponse so that sensitive
 * fields are not exposed and HouseID can be included without affecting
 * other consumers.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeHousingResponse {

    /** MongoDB document _id — used as employeeId in facility reports */
    private String employeeId;

    /** Housing service house ID assigned by HR; null if not yet assigned */
    private String houseId;

    private String firstName;
    private String preferredName;
    private String cellPhone;
}
