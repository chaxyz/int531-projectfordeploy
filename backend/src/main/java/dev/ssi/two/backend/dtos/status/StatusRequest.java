package dev.ssi.two.backend.dtos.status;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.ssi.two.backend.utils.Constant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StatusRequest {
    @NotBlank(message = "Status name is required")
    @Size(max = Constant.STATUS_NAME_LIMIT, message = "Name too long")
    private String name;

    @Size(max = Constant.STATUS_DESCRIPTION_LIMIT, message = "Description too long")
    private String description;

    @Size(max = Constant.STATUS_COLOR_LIMIT, message = "Color too long")
    private String color;
}
