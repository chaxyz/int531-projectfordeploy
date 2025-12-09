package dev.ssi.two.backend.dtos.collab;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.ssi.two.backend.models.AccessLevel;
import dev.ssi.two.backend.models.BoardAccessStatus;
import dev.ssi.two.backend.utils.FormatUtils;
import lombok.Data;

import java.util.Date;

@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class CollabResponse {
    private String oid;
    private String name;
    private String email;
    private AccessLevel accessRight;
    private BoardAccessStatus status;
    private Date addedOn;

    public String getAddedOn() {
        return FormatUtils.formatDateTime(addedOn);
    }
}