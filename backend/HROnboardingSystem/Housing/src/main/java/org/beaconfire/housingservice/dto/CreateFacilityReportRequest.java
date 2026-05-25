package org.beaconfire.housingservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateFacilityReportRequest {

    @NotNull(message = "Facility ID is required")
    private Integer facilityId;

    @NotBlank(message = "Employee ID is required")
    private String employeeId;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;
}