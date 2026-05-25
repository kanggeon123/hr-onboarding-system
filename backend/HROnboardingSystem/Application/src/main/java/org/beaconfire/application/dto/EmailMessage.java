package org.beaconfire.application.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class EmailMessage {

    @NotBlank(message = "email 'to' field cannot be blank")
    private String to;

    @NotBlank(message = "email 'subject' field cannot be blank")
    private String subject;

    @NotBlank(message = "email 'body' field cannot be blank")
    private String body;
}