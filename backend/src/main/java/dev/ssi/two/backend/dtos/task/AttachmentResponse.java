package dev.ssi.two.backend.dtos.task;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class AttachmentResponse {
    private Long id;
    private String filename;
    private String filePath;
    private long size;
}