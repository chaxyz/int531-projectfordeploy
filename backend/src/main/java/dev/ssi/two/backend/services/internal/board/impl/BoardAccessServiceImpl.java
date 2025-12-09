package dev.ssi.two.backend.services.internal.board.impl;

import dev.ssi.two.backend.dtos.collab.*;
import dev.ssi.two.backend.dtos.mail.EmailRequest;
import dev.ssi.two.backend.entities.external.User;
import dev.ssi.two.backend.entities.internal.Board;
import dev.ssi.two.backend.entities.internal.BoardAccess;
import dev.ssi.two.backend.entities.internal.BoardAccessId;
import dev.ssi.two.backend.exceptions.ConflictException;
import dev.ssi.two.backend.exceptions.ForbiddenException;
import dev.ssi.two.backend.exceptions.NotFoundException;
import dev.ssi.two.backend.exceptions.SendMailException;
import dev.ssi.two.backend.models.AccessLevel;
import dev.ssi.two.backend.models.AuthType;
import dev.ssi.two.backend.models.BoardAccessStatus;
import dev.ssi.two.backend.repositories.internal.BoardAccessRepository;
import dev.ssi.two.backend.repositories.internal.BoardRepository;
import dev.ssi.two.backend.services.external.UserService;
import dev.ssi.two.backend.services.internal.MailService;
import dev.ssi.two.backend.services.internal.auth.AzureService;
import dev.ssi.two.backend.services.internal.board.BoardAccessService;
import dev.ssi.two.backend.utils.DotEnvUtil;
import dev.ssi.two.backend.utils.ErrorMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BoardAccessServiceImpl implements BoardAccessService {

    private final UserService userService;
    private final MailService mailService;
    private final AzureService azureService;
    private final BoardRepository boardRepository;
    private final BoardAccessRepository boardAccessRepository;

    private Board getBoardById(String boardId) {
        return boardRepository.findById(boardId)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.BOARD_NOT_FOUND.getMessage()));
    }

    @Override
    public boolean canViewBoard(Board board) {
        return board.isPublic() || isOwner(board) || hasAcceptedAccess(board);
    }

    @Override
    public boolean canEditBoard(Board board) {
        return isOwner(board) || (hasAcceptedAccess(board) && hasWriteAccess(board));
    }

    @Override
    public boolean isOwner(Board board) {
        return board.getOwnerId().equals(userService.getAuthenticatedUser().getOid());
    }

    @Override
    public List<BoardAccess> getAllCollaborations(String boardId) {
        return boardAccessRepository.findAllByBoardIdOrderByAddedOnAsc(boardId);
    }

    @Override
    public List<CollabResponse> getAllCollaborationsResponse(String boardId) {
        Board board = getBoardById(boardId);
        canViewBoard(board);
        return getAllCollaborations(boardId).stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public BoardAccess getCollaboration(String boardId, String collabId) {
        return boardAccessRepository.findById(new BoardAccessId(collabId, boardId))
                .orElseThrow(() -> new NotFoundException(ErrorMessage.BOARD_COLLABORATOR_NOT_FOUND.getMessage()));
    }

    @Override
    public CollabResponse getCollaborationResponse(String boardId, String collabId) {
        Board board = getBoardById(boardId);
        canViewBoard(board);
        return convertToDto(getCollaboration(boardId, collabId));
    }

    @Override
    public CollabStatusResponse getCollaborationStatusResponse(String boardId) {
        User user = userService.getAuthenticatedUser();
        BoardAccess collab = getCollaboration(boardId, user.getOid());

        if (collab.getStatus() != BoardAccessStatus.PENDING) {
            throw new IllegalArgumentException(ErrorMessage.NOT_BOARD_PENDING.getMessage());
        }

        Board board = getBoardById(boardId);
        User owner = userService.findByOid(board.getOwnerId());

        CollabStatusResponse response = new CollabStatusResponse();
        response.setAccessRight(collab.getAccessLevel());
        response.setStatus(collab.getStatus());
        response.setBoardName(board.getName());
        response.setOwnerName(owner.getName());
        return response;
    }

    @Transactional
    @Override
    public CollabResponse addCollaboration(String boardId, CollabRequest request) {
        Board board = getBoardById(boardId);
        isOwner(board);

        if (request.getAccessRight() == null || !request.getAccessRight().matches("^(READ|WRITE)$")) {
            throw new IllegalArgumentException(ErrorMessage.INVALID_ACCESS_RIGHT.getMessage());
        }

        User authenticatedUser = userService.getAuthenticatedUser();
        User targetUser = findUserByEmail(request.getEmail(), authenticatedUser);

        validateCollaboration(board, targetUser);

        BoardAccess newBoardAccess = BoardAccess.builder()
                .boardId(boardId)
                .oid(targetUser.getOid())
                .accessLevel(AccessLevel.valueOf(request.getAccessRight()))
                .status(BoardAccessStatus.PENDING)
                .build();
        boardAccessRepository.save(newBoardAccess);

        sendCollaborationEmail(board, request.getEmail(), request.getAccessRight(), authenticatedUser);

        log.info("Collaboration added: Board {}, User {}, Access Level {}", boardId, request.getEmail(), request.getAccessRight());

        return convertToDto(newBoardAccess);
    }

    @Transactional
    @Override
    public CollabResponse updateCollaboration(String boardId, String collabId, CollabAccessLevelRequest request) {
        Board board = getBoardById(boardId);
        isOwner(board);

        if (request.getAccessRight() == null || !request.getAccessRight().matches("^(READ|WRITE)$")) {
            throw new IllegalArgumentException(ErrorMessage.INVALID_ACCESS_RIGHT.getMessage());
        }

        BoardAccess boardAccess = getCollaboration(boardId, collabId);
        boardAccess.setAccessLevel(AccessLevel.valueOf(request.getAccessRight()));

        return convertToDto(boardAccessRepository.save(boardAccess));
    }

    @Transactional
    @Override
    public CollabResponse removeCollaboration(String boardId, String collabId) {
        Board board = getBoardById(boardId);

        boolean isOwner = board.getOwnerId().equals(userService.getAuthenticatedUser().getOid());
        BoardAccess boardAccess = getCollaboration(boardId, collabId);
        if (!isOwner && !boardAccess.getOid().equals(userService.getAuthenticatedUser().getOid())) {
            throw new ForbiddenException(ErrorMessage.BOARD_FORBIDDEN.getMessage());
        }

        boardAccessRepository.delete(boardAccess);

        return convertToDto(boardAccess);
    }

    @Transactional
    @Override
    public CollabStatusResponse acceptOrRejectCollaboration(String boardId, CollabAcceptOrRejectRequest request) {
        User user = userService.getAuthenticatedUser();
        BoardAccess boardAccess = getCollaboration(boardId, user.getOid());

        if (boardAccess.getStatus() == BoardAccessStatus.ACCEPTED) {
            throw new ConflictException(ErrorMessage.ALREADY_IN_BOARD.getMessage());
        }

        if (request.getStatus() == BoardAccessStatus.ACCEPTED) {
            boardAccess.setStatus(BoardAccessStatus.ACCEPTED);
            boardAccessRepository.save(boardAccess);
        } else {
            boardAccessRepository.delete(boardAccess);
        }

        Board board = getBoardById(boardId);
        User owner = userService.findByOid(board.getOwnerId());

        CollabStatusResponse response = new CollabStatusResponse();
        response.setAccessRight(boardAccess.getAccessLevel());
        response.setStatus(boardAccess.getStatus());
        response.setBoardName(board.getName());
        response.setOwnerName(owner.getName());
        return response;
    }

    @Override
    public CollabResponse convertToDto(BoardAccess boardAccess) {
        User collaborator = userService.findByOid(boardAccess.getOid());
        CollabResponse response = new CollabResponse();
        response.setOid(collaborator.getOid());
        response.setName(collaborator.getName());
        response.setEmail(collaborator.getEmail());
        response.setAccessRight(boardAccess.getAccessLevel());
        response.setStatus(boardAccess.getStatus());
        response.setAddedOn(boardAccess.getAddedOn());
        return response;
    }

    private User findUserByEmail(String email, User authenticatedUser) {
        User user;
        if (authenticatedUser.getAuthType() == AuthType.AZURE) {
            user = azureService.getUserDetailsByEmail(email, authenticatedUser.getAccessToken());
            if (user == null) {
                user = userService.findByEmail(email);
            }
        } else {
            user = userService.findByEmail(email, true);
        }

        if (user == null) {
            throw new NotFoundException(ErrorMessage.USER_NOT_FOUND.getMessage());
        }

        return user;
    }

    private void validateCollaboration(Board board, User user) {
        if (board.getOwnerId().equals(user.getOid()) || boardAccessRepository.existsByBoardIdAndOid(board.getId(), user.getOid())) {
            throw new ConflictException(ErrorMessage.ALREADY_IN_BOARD.getMessage());
        }
    }

    private void sendCollaborationEmail(Board board, String email, String accessLevel, User adder) {
        try {
            EmailRequest emailRequest = new EmailRequest();
            emailRequest.setTo(email);
            emailRequest.setSubject(String.format("%s has invited you to collaborate with %s access right on %s",
                    adder.getName(), accessLevel, board.getName()));

            emailRequest.setBody(formatEmailBody(adder.getName(), board.getName(), accessLevel, board.getId()));
            mailService.sendMail(emailRequest);
        } catch (Exception e) {
            String message = String.format(
                    "We could not send e-mail to %s. They can accept the invitation at %s/board/%s/collab/invitations",
                    email, DotEnvUtil.FRONTEND_URL, board.getId()
            );
            throw new SendMailException(message);
        }
    }

    private String formatEmailBody(String adderName, String boardName, String accessLevel, String boardId) {
        return String.format("""
                        <!DOCTYPE html>
                        <html lang="en">
                        <head>
                            <meta charset="UTF-8">
                            <meta name="viewport" content="width=device-width, initial-scale=1.0">
                            <title>Board Invitation</title>
                        </head>
                        <body style="display: flex; margin: 10px;">
                            <div style="background-color: #ffffff; box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1); border-radius: 8px; padding: 24px; width: 100%%;">
                                <h1 style="font-size: 1.5rem; font-weight: 600; color: #1f2937; margin-bottom: 16px;">Board Invitation</h1>
                                <div style="color: #4b5563; margin-bottom: 16px;">
                                    <p><strong>Invitation from:</strong> <span id="adderName">%s</span></p>
                                    <p><strong>Board:</strong> <span id="boardName">%s</span></p>
                                    <p><strong>Access Right:</strong> <span id="accessRight">%s</span></p>
                                </div>
                                <div style="margin-top: 24px;">
                                    <a href="%s/board/%s/collab/invitations"
                                       style="display: inline-block; background-color: #2563eb; color: #ffffff; font-weight: 600; padding: 8px 16px; border-radius: 4px; text-decoration: none; text-align: center;">
                                        Click to Confirm
                                    </a>
                                </div>
                            </div>
                        </body>
                        </html>
                        """, adderName
                , boardName, accessLevel, DotEnvUtil.FRONTEND_URL, boardId
        );
    }

    private Optional<BoardAccess> getBoardAccess(Board board) {
        try {
            return Optional.of(getCollaboration(board.getId(), userService.getAuthenticatedUser().getOid()));
        } catch (ForbiddenException e) {
            return Optional.empty();
        }
    }

    private boolean hasAcceptedAccess(Board board) {
        return getBoardAccess(board).map(access -> access.getStatus() == BoardAccessStatus.ACCEPTED).orElse(false);
    }

    private boolean hasWriteAccess(Board board) {
        return getBoardAccess(board).map(access -> access.getAccessLevel() == AccessLevel.WRITE).orElse(false);
    }
}
