package org.beaconfire.housingservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateFacilityReportStatusRequest {

    @NotBlank(message = "Status is required")
    private String status;
}