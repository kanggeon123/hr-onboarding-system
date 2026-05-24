package org.beaconfire.application.dto;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
// use variable name as field name
@JsonAutoDetect(
        // allow private
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        // no normal getter
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        // no normal getter
        setterVisibility = JsonAutoDetect.Visibility.NONE,
        // no boolean isGetter
        isGetterVisibility = JsonAutoDetect.Visibility.NONE
)
public class PersonalDocumentResult {
    private String Title;
    private String Path;
    private Date CreateDate;
}
