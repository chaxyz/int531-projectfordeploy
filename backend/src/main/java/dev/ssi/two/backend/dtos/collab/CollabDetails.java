package dev.ssi.two.backend.dtos.collab;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.ssi.two.backend.dtos.status.StatusResponse;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class CollabDetails {
    private Long id;
    private String title;
    private String description;
    private String assignees;
    private StatusResponse status;
}