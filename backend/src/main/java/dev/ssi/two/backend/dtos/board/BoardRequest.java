package dev.ssi.two.backend.dtos.board;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.ssi.two.backend.models.Visibility;
import dev.ssi.two.backend.utils.Constant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BoardRequest {
    @NotBlank(message = "Board name cannot be empty")
    @Size(max = Constant.BOARD_NAME_LIMIT, message = "Board name too long")
    private String name;

    private String visibility = Visibility.PRIVATE.name();
}

