package org.beaconfire.application.document;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.Data;

@Data
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE
)
public class ContactDoc {
    private String ID;
    private String FirstName;
    private String LastName;
    private String CellPhone;
    private String AlternatePhone;
    private String Email;
    private String Relationship;
    private String Type;
}
