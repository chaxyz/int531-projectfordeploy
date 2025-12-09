package dev.ssi.two.backend.services.internal.board;

import dev.ssi.two.backend.dtos.board.BoardRequest;
import dev.ssi.two.backend.dtos.board.BoardResponse;
import dev.ssi.two.backend.dtos.board.BoardWithCollabResponse;
import dev.ssi.two.backend.entities.external.User;
import dev.ssi.two.backend.entities.internal.Board;

import java.util.List;

public interface BoardService {
    List<Board> getBoardsByOwner(String ownerId);

    List<Board> getBoardsByCollaborator(String collabId);

    Board getBoardById(String boardId);

    BoardResponse getBoardResponse(String boardId);

    BoardResponse createBoard(BoardRequest request);

    BoardResponse updateBoardDetails(String boardId, BoardRequest request);

    BoardResponse updateBoardVisibility(String boardId, String visibility);

    Board deleteBoard(String boardId);

    User getOwner(String boardId);

    BoardWithCollabResponse getBoardsForUser();
}