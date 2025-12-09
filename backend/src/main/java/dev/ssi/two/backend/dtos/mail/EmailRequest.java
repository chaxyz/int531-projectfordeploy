package dev.ssi.two.backend.dtos.mail;

import lombok.Data;

@Data
public class EmailRequest {
    private String to;
    private String subject;
    private String body;
}

