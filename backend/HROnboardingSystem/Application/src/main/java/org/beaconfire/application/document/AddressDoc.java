package org.beaconfire.employee.document;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
public class AddressDoc {

    @Field("ID")
    private String id;

    @Field("AddressLine1")
    private String addressLine1;

    @Field("AddressLine2")
    private String addressLine2;

    @Field("City")
    private String city;

    @Field("State")
    private String state;

    @Field("ZipCode")
    private String zipCode;
}
