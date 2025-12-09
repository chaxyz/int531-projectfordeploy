package dev.ssi.two.backend.controllers;

import dev.ssi.two.backend.dtos.collab.*;
import dev.ssi.two.backend.services.internal.board.BoardAccessService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v3/boards/{boardId}/collabs")
@RequiredArgsConstructor
public class CollabController {
    private final BoardAccessService boardAccessService;

    @GetMapping
    public ResponseEntity<List<CollabResponse>> getCollabs(@PathVariable String boardId) {
        List<CollabResponse> response = boardAccessService.getAllCollaborationsResponse(boardId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{collabId}")
    public ResponseEntity<CollabResponse> getCollab(@PathVariable String boardId, @PathVariable String collabId) {
        CollabResponse response = boardAccessService.getCollaborationResponse(boardId, collabId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    public ResponseEntity<CollabStatusResponse> getCollabStatus(@PathVariable String boardId) {
        CollabStatusResponse response = boardAccessService.getCollaborationStatusResponse(boardId);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CollabResponse> createCollab(@PathVariable String boardId, @Valid @RequestBody CollabRequest request) {
        CollabResponse response = boardAccessService.addCollaboration(boardId, request);
        return ResponseEntity.status(201).body(response);
    }

    @PatchMapping("/{collabId}")
    public ResponseEntity<CollabResponse> updateCollab(@PathVariable String boardId, @PathVariable String collabId,
                                                       @Valid @RequestBody CollabAccessLevelRequest request) {
        CollabResponse response = boardAccessService.updateCollaboration(boardId, collabId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/status")
    public ResponseEntity<CollabStatusResponse> acceptOrRejectCollab(@PathVariable String boardId, @Valid @RequestBody CollabAcceptOrRejectRequest request) {
        CollabStatusResponse response = boardAccessService.acceptOrRejectCollaboration(boardId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{collabId}")
    public ResponseEntity<CollabResponse> deleteCollab(@PathVariable String boardId, @PathVariable String collabId) {
        CollabResponse response = boardAccessService.removeCollaboration(boardId, collabId);
        return ResponseEntity.ok(response);
    }
}
