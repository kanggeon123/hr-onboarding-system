package org.beaconfire.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VisaStatusDto {
    private String employeeId;
    private String name;
    private String workAuthorization;
    private LocalDate expirationDate;
    private Long daysLeft;
    private List<DocumentDto> documents;

    private Integer applicationId;
    private String applicationStatus;
    private String action;
}