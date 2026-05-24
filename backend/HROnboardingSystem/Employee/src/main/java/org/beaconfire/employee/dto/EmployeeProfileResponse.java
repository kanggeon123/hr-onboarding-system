package org.beaconfire.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeProfileResponse {
    private Long id;
    private Long userId;

    private String firstName;
    private String lastName;
    private String middleName;
    private String preferredName;

    private String avatarUrl;

    private LocalDate dateOfBirth;
    private String gender;

    private String ssnLastFour;

    private String personalEmail;
    private String workEmail;

    private String cellPhone;
    private String workPhone;

    private String workAuthorization;
    private LocalDate workAuthorizationStartDate;
    private LocalDate workAuthorizationEndDate;

    private LocalDate employmentStartDate;
    private LocalDate employmentEndDate;
}
