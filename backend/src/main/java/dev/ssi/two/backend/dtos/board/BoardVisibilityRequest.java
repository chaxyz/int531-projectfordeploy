package dev.ssi.two.backend.dtos.board;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.ssi.two.backend.models.Visibility;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BoardVisibilityRequest {
    @NotBlank(message = "Visibility is required")
    private String visibility = Visibility.PRIVATE.name();
}
