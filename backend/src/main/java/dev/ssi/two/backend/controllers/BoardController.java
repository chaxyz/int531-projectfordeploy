package dev.ssi.two.backend.controllers;

import dev.ssi.two.backend.dtos.board.BoardRequest;
import dev.ssi.two.backend.dtos.board.BoardResponse;
import dev.ssi.two.backend.dtos.board.BoardVisibilityRequest;
import dev.ssi.two.backend.dtos.board.BoardWithCollabResponse;
import dev.ssi.two.backend.entities.internal.Board;
import dev.ssi.two.backend.services.internal.board.BoardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v3/boards")
@RequiredArgsConstructor
public class BoardController {
    private final BoardService boardService;

    @GetMapping
    public ResponseEntity<BoardWithCollabResponse> getBoards() {
        BoardWithCollabResponse response = boardService.getBoardsForUser();
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<BoardResponse> createBoard(@RequestBody(required = false) @Valid BoardRequest request) {
        BoardResponse boardResponse = boardService.createBoard(request);
        return ResponseEntity.status(201).body(boardResponse);
    }

    @GetMapping("/{boardId}")
    public ResponseEntity<BoardResponse> getBoard(@PathVariable String boardId) {
        BoardResponse boardResponse = boardService.getBoardResponse(boardId);
        return ResponseEntity.ok(boardResponse);
    }

    @PutMapping("/{boardId}")
    public ResponseEntity<BoardResponse> updateBoard(@PathVariable String boardId, @RequestBody @Valid BoardRequest request) {
        if (request == null) return ResponseEntity.badRequest().build();
        BoardResponse boardResponse = boardService.updateBoardDetails(boardId, request);
        return ResponseEntity.ok(boardResponse);
    }

    @PatchMapping("/{boardId}")
    public ResponseEntity<BoardResponse> updateBoardVisibility(@PathVariable String boardId, @RequestBody @Valid BoardVisibilityRequest request) {
        if (request == null) return ResponseEntity.badRequest().build();
        BoardResponse boardResponse = boardService.updateBoardVisibility(boardId, request.getVisibility());
        return ResponseEntity.ok(boardResponse);
    }

    @DeleteMapping("/{boardId}")
    public ResponseEntity<Board> deleteBoard(@PathVariable String boardId) {
        Board board = boardService.deleteBoard(boardId);
        return ResponseEntity.ok(board);
    }
}