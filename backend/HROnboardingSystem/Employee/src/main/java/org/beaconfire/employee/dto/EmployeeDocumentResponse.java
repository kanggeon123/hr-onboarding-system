package org.beaconfire.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeDocumentResponse {
    private Long id;
    private String documentName;
    private String documentType;
    private String previewUrl;
    private String downloadUrl;
    private LocalDateTime createdDate;
}
