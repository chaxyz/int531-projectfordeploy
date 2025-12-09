package dev.ssi.two.backend.dtos.status;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StatusResponse {
    private Long id;
    private String boardId;
    private String name;
    private String description;
    private String color;
    private boolean modifiable;
}
