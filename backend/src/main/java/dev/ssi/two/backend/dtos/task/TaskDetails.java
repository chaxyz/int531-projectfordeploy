package dev.ssi.two.backend.dtos.task;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.ssi.two.backend.dtos.BaseDetails;
import dev.ssi.two.backend.dtos.status.StatusResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class TaskDetails extends BaseDetails {
    private Long id;
    private String title;
    private String description;
    private String assignees;
    private StatusResponse status;
    private List<AttachmentResponse> attachments;
}