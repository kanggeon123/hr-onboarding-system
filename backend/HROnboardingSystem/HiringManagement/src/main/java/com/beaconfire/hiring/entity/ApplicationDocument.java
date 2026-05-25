package com.beaconfire.hiring.entity;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationDocument {
    @Field("ID")
    private String id;

    @Field("Title")
    private String title;

    @Field("Path")
    private String path;

    @Field("isRequired")
    private Boolean required;

    @Field("Comment")
    private String hrComment;

    @Field("CreateDate")
    private LocalDateTime createdAt;
}
