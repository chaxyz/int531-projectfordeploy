package dev.ssi.two.backend.dtos.collab;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.ssi.two.backend.models.AccessLevel;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CollabRequest {
    //    @NotBlank(message = "Email is required")
    private String email;

    //    @NotBlank(message = "Access right is required")
    private String accessRight = AccessLevel.READ.name();
}