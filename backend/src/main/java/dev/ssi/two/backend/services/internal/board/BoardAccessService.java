package dev.ssi.two.backend.services.internal.board;

import dev.ssi.two.backend.dtos.collab.*;
import dev.ssi.two.backend.entities.internal.Board;
import dev.ssi.two.backend.entities.internal.BoardAccess;

import java.util.List;

public interface BoardAccessService {
    boolean canViewBoard(Board board);

    boolean canEditBoard(Board board);

    boolean isOwner(Board board);

    List<BoardAccess> getAllCollaborations(String boardId);

    List<CollabResponse> getAllCollaborationsResponse(String boardId);

    BoardAccess getCollaboration(String boardId, String collabId);

    CollabResponse getCollaborationResponse(String boardId, String collabId);

    CollabStatusResponse getCollaborationStatusResponse(String boardId);

    CollabResponse addCollaboration(String boardId, CollabRequest request);

    CollabResponse updateCollaboration(String boardId, String collabId, CollabAccessLevelRequest request);

    CollabResponse removeCollaboration(String boardId, String collabId);

    CollabStatusResponse acceptOrRejectCollaboration(String boardId, CollabAcceptOrRejectRequest request);

    CollabResponse convertToDto(BoardAccess boardAccess);
}