package org.beaconfire.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeSummaryResponse {
    private Long id;
    private Long userId;

    private String legalFullName;
    private String preferredName;

    private String ssnLastFour;
    private LocalDate employmentStartDate;
    private String visaStatus;
}
