package org.beaconfire.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeSummaryResponse {

    private String id;
    private String userId;

    private String legalFullName;
    private String preferredName;

    private String ssnLastFour;
    private Date   employmentStartDate;
    private String visaType;
}
