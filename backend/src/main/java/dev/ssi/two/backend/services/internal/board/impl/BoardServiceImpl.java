package dev.ssi.two.backend.services.internal.board.impl;

import com.aventrix.jnanoid.jnanoid.NanoIdUtils;
import dev.ssi.two.backend.dtos.board.BoardCollabResponse;
import dev.ssi.two.backend.dtos.board.BoardRequest;
import dev.ssi.two.backend.dtos.board.BoardResponse;
import dev.ssi.two.backend.dtos.board.BoardWithCollabResponse;
import dev.ssi.two.backend.entities.external.User;
import dev.ssi.two.backend.entities.internal.Board;
import dev.ssi.two.backend.entities.internal.BoardAccess;
import dev.ssi.two.backend.entities.internal.TaskStatus;
import dev.ssi.two.backend.exceptions.BadRequestException;
import dev.ssi.two.backend.exceptions.NotFoundException;
import dev.ssi.two.backend.models.Visibility;
import dev.ssi.two.backend.repositories.internal.BoardAccessRepository;
import dev.ssi.two.backend.repositories.internal.BoardRepository;
import dev.ssi.two.backend.repositories.internal.TaskRepository;
import dev.ssi.two.backend.repositories.internal.TaskStatusRepository;
import dev.ssi.two.backend.services.external.UserService;
import dev.ssi.two.backend.services.internal.board.BoardAccessService;
import dev.ssi.two.backend.services.internal.board.BoardService;
import dev.ssi.two.backend.utils.ErrorMessage;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BoardServiceImpl implements BoardService {

    private final BoardRepository boardRepository;
    private final UserService userService;
    private final BoardAccessRepository boardAccessRepository;
    private final TaskRepository taskRepository;
    private final TaskStatusRepository taskStatusRepository;
    private final BoardAccessService boardAccessService;
    private final ModelMapper modelMapper;

    @Override
    public List<Board> getBoardsByOwner(String ownerId) {
        return boardRepository.findAllByOwnerIdOrderByCreatedOnAsc(ownerId);
    }

    @Override
    public List<Board> getBoardsByCollaborator(String collabId) {
        return boardRepository.findAllByCollabId(collabId);
    }

    @Override
    public Board getBoardById(String boardId) {
        return boardRepository.findById(boardId)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.BOARD_NOT_FOUND.getMessage()));
    }

    @Override
    public BoardResponse getBoardResponse(String boardId) {
        Board board = getBoardById(boardId);
        boardAccessService.canViewBoard(board);
        return convertBoardToResponse(board);
    }

    @Transactional
    @Override
    public BoardResponse createBoard(BoardRequest request) {
        User currentUser = userService.getAuthenticatedUser();
        Board board = modelMapper.map(request, Board.class);
        board.setId(generateUniqueNanoId());
        board.setOwnerId(currentUser.getOid());

        Board savedBoard = boardRepository.save(board);
        createDefaultTaskStatuses(savedBoard);

        return convertBoardToResponse(savedBoard);
    }

    @Transactional
    @Override
    public BoardResponse updateBoardDetails(String boardId, BoardRequest request) {
        Board board = getBoardById(boardId);
        boardAccessService.canEditBoard(board);
        modelMapper.map(request, board);

        Board updatedBoard = boardRepository.save(board);
        return convertBoardToResponse(updatedBoard);
    }

    @Transactional
    @Override
    public BoardResponse updateBoardVisibility(String boardId, String visibility) {
        Board board = getBoardById(boardId);
        boardAccessService.isOwner(board);
        board.setVisibility(parseVisibility(visibility));

        Board updatedBoard = boardRepository.save(board);
        return convertBoardToResponse(updatedBoard);
    }

    @Transactional
    @Override
    public Board deleteBoard(String boardId) {
        Board board = getBoardById(boardId);

        boardAccessService.isOwner(board);

        // Delete all related entities
        boardAccessRepository.deleteAllByBoardId(boardId);
        taskRepository.deleteAllByBoardId(boardId);
        taskStatusRepository.deleteAllByBoardId(boardId);

        // Delete the board
        boardRepository.delete(board);

        return board;
    }

    @Override
    public User getOwner(String boardId) {
        return userService.findByOid(getBoardById(boardId).getOwnerId());
    }

    @Override
    public BoardWithCollabResponse getBoardsForUser() {
        String userId = userService.getAuthenticatedUser().getOid();
        User user = userService.findByOid(userId);

        List<BoardResponse> personalBoards = getBoardsByOwner(userId).stream()
                .map(this::convertBoardToResponse)
                .collect(Collectors.toList());

        List<BoardCollabResponse> collabBoards = getBoardsByCollaborator(userId).stream()
                .map(board -> convertBoardToCollabResponse(board, user))
                .collect(Collectors.toList());

        BoardWithCollabResponse response = new BoardWithCollabResponse();
        response.setPersonalBoards(personalBoards);
        response.setCollabBoards(collabBoards);
        return response;
    }

    private String generateUniqueNanoId() {
        String newId;
        do {
            newId = NanoIdUtils.randomNanoId().substring(0, 10);
        } while (boardRepository.existsById(newId));
        return newId;
    }

    private void createDefaultTaskStatuses(Board board) {
        List<TaskStatus> statuses = List.of(
                new TaskStatus("No Status", true, false, "#000000", board),
                new TaskStatus("To Do", false, true, "#FF0000", board),
                new TaskStatus("Doing", false, true, "#00FF00", board),
                new TaskStatus("Done", true, false, "#0000FF", board)
        );
        taskStatusRepository.saveAll(statuses);
    }

    private Visibility parseVisibility(String visibility) {
        try {
            return Visibility.valueOf(visibility.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid visibility value: " + visibility);
        }
    }

    private BoardResponse convertBoardToResponse(Board board) {
        User owner = getOwner(board.getId());
        Set<BoardAccess> collabs = new HashSet<>(boardAccessService.getAllCollaborations(board.getId()));
        BoardResponse response = new BoardResponse();
        response.setId(board.getId());
        response.setName(board.getName());
        response.setVisibility(board.getVisibility().name());
        response.setOwner(owner.toUserResponse());
        response.setCollabs(collabs.stream()
                .map(boardAccessService::convertToDto)
                .collect(Collectors.toSet()));

        return response;
    }

    private BoardCollabResponse convertBoardToCollabResponse(Board board, User user) {
        User owner = getOwner(board.getId());
        BoardAccess collab = boardAccessService.getCollaboration(board.getId(), user.getOid());
        BoardCollabResponse response = new BoardCollabResponse();
        response.setId(board.getId());
        response.setName(board.getName());
        response.setVisibility(board.getVisibility().name());
        response.setOwner(owner.toUserResponse());
        response.setAccessRight(collab.getAccessLevel());
        response.setStatus(collab.getStatus());
        return response;
    }
}