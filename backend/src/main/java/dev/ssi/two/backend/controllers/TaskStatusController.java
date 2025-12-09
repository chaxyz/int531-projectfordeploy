package dev.ssi.two.backend.controllers;

import dev.ssi.two.backend.dtos.status.StatusDetails;
import dev.ssi.two.backend.dtos.status.StatusRequest;
import dev.ssi.two.backend.dtos.status.StatusResponse;
import dev.ssi.two.backend.services.internal.status.TaskStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v3/boards/{boardId}/statuses")
@RequiredArgsConstructor
public class TaskStatusController {

    private final TaskStatusService taskStatusService;

    @GetMapping
    public ResponseEntity<List<StatusResponse>> getStatusesV3(@PathVariable String boardId) {
        List<StatusResponse> statuses = taskStatusService.getStatuses(boardId);
        return ResponseEntity.ok(statuses);
    }

    @GetMapping("/{statusId}")
    public ResponseEntity<StatusDetails> getStatusV3(
            @PathVariable String boardId,
            @PathVariable Long statusId
    ) {
        StatusDetails statusDetails = taskStatusService.getStatusDetails(boardId, statusId);
        return ResponseEntity.ok(statusDetails);
    }

    @PostMapping
    public ResponseEntity<StatusResponse> createStatusV3(
            @PathVariable String boardId,
            @RequestBody @Valid StatusRequest request
    ) {
        StatusResponse createdStatus = taskStatusService.createStatus(boardId, request);
        return ResponseEntity.status(201).body(createdStatus);
    }

    @PutMapping("/{statusId}")
    public ResponseEntity<StatusResponse> updateStatusV3(
            @PathVariable String boardId,
            @PathVariable Long statusId,
            @RequestBody @Valid StatusRequest request
    ) {
        StatusResponse updatedStatus = taskStatusService.updateStatus(boardId, statusId, request);
        return ResponseEntity.ok(updatedStatus);
    }

    @DeleteMapping("/{statusId}")
    public ResponseEntity<StatusResponse> deleteStatusV3(
            @PathVariable String boardId,
            @PathVariable Long statusId
    ) {
        StatusResponse deletedStatus = taskStatusService.deleteStatus(boardId, statusId);
        return ResponseEntity.ok(deletedStatus);
    }

    @DeleteMapping("/{statusId}/{replacementStatusId}")
    public ResponseEntity<StatusResponse> deleteStatusAndTransferTasksV3(
            @PathVariable String boardId,
            @PathVariable Long statusId,
            @PathVariable Long replacementStatusId
    ) {
        StatusResponse deletedStatus = taskStatusService.deleteStatusWithTransfer(
                boardId, statusId, replacementStatusId);
        return ResponseEntity.ok(deletedStatus);
    }
}
