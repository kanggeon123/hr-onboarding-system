package org.beaconfire.application.dto;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationWorkFlowResult {
    private String employeeID;
    private String status;
    private String applicationType;
    private String comment;
    private LocalDateTime createDate;
    private LocalDateTime lastModificationDate;
}
