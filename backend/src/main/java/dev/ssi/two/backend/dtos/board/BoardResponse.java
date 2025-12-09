package dev.ssi.two.backend.dtos.board;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.ssi.two.backend.dtos.collab.CollabResponse;
import dev.ssi.two.backend.dtos.user.UserResponse;
import lombok.Data;

import java.util.Set;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BoardResponse {
    private String id;
    private String name;
    private String visibility;
    private UserResponse owner;
    private Set<CollabResponse> collabs;
}
