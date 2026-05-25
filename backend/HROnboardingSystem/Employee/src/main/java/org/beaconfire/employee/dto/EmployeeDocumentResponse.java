package org.beaconfire.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeDocumentResponse {

    private String id;
    private String title;
    private String comment;
    private String previewUrl;
    private String downloadUrl;
    private Date   createDate;
}
