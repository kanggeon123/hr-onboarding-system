package org.beaconfire.application.dto;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DigitalDocumentResult {
    private String type;
    private Boolean isRequired;
    private String path;
    private String description;
    private String title;
}
