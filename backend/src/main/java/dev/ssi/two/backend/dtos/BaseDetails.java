package dev.ssi.two.backend.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.ssi.two.backend.utils.FormatUtils;
import lombok.Data;

import java.util.Date;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public abstract class BaseDetails {
    private Date createdOn;
    private Date updatedOn;

    public String getCreatedOn() {
        return FormatUtils.formatDateTime(createdOn);
    }

    public String getUpdatedOn() {
        return FormatUtils.formatDateTime(updatedOn);
    }
}
