package org.beaconfire.employee.document;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Date;

@Data
public class PersonalDocumentDoc {

    @Field("ID")
    private String id;

    @Field("Path")
    private String path;

    @Field("Title")
    private String title;

    @Field("Comment")
    private String comment;

    @Field("CreateDate")
    private Date createDate;
}
