package dev.ssi.two.backend.dtos.status;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.ssi.two.backend.dtos.BaseDetails;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StatusDetails extends BaseDetails {
    private Long id;
    private String name;
    private String description;
    private String color;
    private int taskCount;
    private boolean modifiable;
}