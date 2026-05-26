package org.beaconfire.employee.document;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Date;

@Data
public class VisaStatusDoc {

    @Field("ID")
    private String id;

    @Field("VisaType")
    private String visaType;

    @Field("ActiveFlag")
    private Boolean activeFlag;

    @Field("StartDate")
    private Date startDate;

    @Field("EndDate")
    private Date endDate;

    @Field("LastModificationDate")
    private Date lastModificationDate;
}
