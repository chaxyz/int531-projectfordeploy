package dev.ssi.two.backend.dtos.board;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BoardWithCollabResponse {
    private List<BoardResponse> personalBoards;
    private List<BoardCollabResponse> collabBoards;
}
