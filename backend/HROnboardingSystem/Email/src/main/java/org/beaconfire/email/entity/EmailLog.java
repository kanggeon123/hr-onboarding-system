package org.beaconfire.email.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Document(collection = "email_logs")
public class EmailLog {

    @Id
    private String id;
    private String status;
    private String to;
    private String subject;
    private String rawMessage;
    private String errorMessage;
    private LocalDateTime createdAt = LocalDateTime.now();
}