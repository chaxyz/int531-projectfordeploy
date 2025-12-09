package dev.ssi.two.backend.dtos.task;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.ssi.two.backend.utils.Constant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TaskRequest {
    @NotBlank(message = "Title is required")
    @Size(max = Constant.TASK_TITLE_LIMIT, message = "Title too long")
    private String title;

    @Size(max = Constant.TASK_DESCRIPTION_LIMIT, message = "Description too long")
    private String description;

    @Size(max = Constant.TASK_ASSIGNEES_LIMIT, message = "Assignees too long")
    private String assignees;

    @JsonProperty("status")
    private Long statusId;
}