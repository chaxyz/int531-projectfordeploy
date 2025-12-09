package dev.ssi.two.backend.dtos.collab;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.ssi.two.backend.models.BoardAccessStatus;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CollabAcceptOrRejectRequest {
    private BoardAccessStatus status = BoardAccessStatus.PENDING;
}