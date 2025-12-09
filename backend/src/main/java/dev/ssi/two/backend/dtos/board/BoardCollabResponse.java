package dev.ssi.two.backend.dtos.board;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.ssi.two.backend.dtos.user.UserResponse;
import dev.ssi.two.backend.models.AccessLevel;
import dev.ssi.two.backend.models.BoardAccessStatus;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BoardCollabResponse {
    private String id;
    private String name;
    private String visibility;
    private UserResponse owner;
    private AccessLevel accessRight;
    private BoardAccessStatus status;
}
