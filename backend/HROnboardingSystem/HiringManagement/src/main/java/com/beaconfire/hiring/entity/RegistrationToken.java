package com.beaconfire.hiring.entity;

import jakarta.validation.constraints.Email;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Document(collection = "RegistrationToken")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistrationToken {
    @Id
    private String id;

    @Indexed(unique = true)
    @Field("Token")
    private String token;

    @Email
    @Indexed
    @Field("Email")
    private String email;

    @Field("ExpirationDate")
    private LocalDateTime expirationDate;

    @Field("ActiveFlag")
    private Boolean activeFlag;

    @Field("CreateDate")
    private LocalDateTime createdAt;
}
