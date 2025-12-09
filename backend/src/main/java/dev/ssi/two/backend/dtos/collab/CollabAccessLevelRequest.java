package dev.ssi.two.backend.dtos.collab;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.ssi.two.backend.models.AccessLevel;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CollabAccessLevelRequest {
    //    @NotBlank(message = "Access Rights cannot be empty")
    private String accessRight = AccessLevel.READ.name();
}
