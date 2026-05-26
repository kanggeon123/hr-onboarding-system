package org.beaconfire.application.dto;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class PersonalDocumentResult {
    private String title;
    private String path;
    private Date createDate;
}
