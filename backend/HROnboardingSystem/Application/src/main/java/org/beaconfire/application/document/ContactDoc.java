package org.beaconfire.employee.document;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
public class ContactDoc {

    @Field("ID")
    private String id;

    @Field("FirstName")
    private String firstName;

    @Field("LastName")
    private String lastName;

    @Field("CellPhone")
    private String cellPhone;

    @Field("AlternatePhone")
    private String alternatePhone;

    @Field("Email")
    private String email;

    @Field("Relationship")
    private String relationship;

    @Field("Type")
    private String type;
}
