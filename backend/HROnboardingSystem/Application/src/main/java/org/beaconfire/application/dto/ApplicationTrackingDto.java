package org.beaconfire.application.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationTrackingDto {
    private Integer id;
    private String name;
    private String applicationType;
    private String status;
    private LocalDateTime lastModificationDate;
}