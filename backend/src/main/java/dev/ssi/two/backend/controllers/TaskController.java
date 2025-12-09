package dev.ssi.two.backend.controllers;

import dev.ssi.two.backend.dtos.task.TaskDetails;
import dev.ssi.two.backend.dtos.task.TaskRequest;
import dev.ssi.two.backend.dtos.task.TaskResponse;
import dev.ssi.two.backend.services.internal.task.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/v3/boards/{boardId}/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public ResponseEntity<List<TaskResponse>> getTasks(
            @PathVariable String boardId,
            @RequestParam(defaultValue = "createdOn") String[] sortBy,
            @RequestParam(defaultValue = "ASC") String[] sortDirection,
            @RequestParam(defaultValue = "") String[] filterStatuses) {
        List<TaskResponse> tasks = taskService.getTasks(boardId, sortBy, sortDirection, filterStatuses);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<TaskDetails> getTask(
            @PathVariable String boardId,
            @PathVariable Long taskId) {
        TaskDetails taskDetails = taskService.getTaskDetails(boardId, taskId);
        return ResponseEntity.ok(taskDetails);
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable String boardId,
            @RequestBody @Valid TaskRequest request) {
        TaskResponse createdTask = taskService.createTask(boardId, request);
        return ResponseEntity.status(201).body(createdTask);
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable String boardId,
            @PathVariable Long taskId,
            @RequestPart(value = "data", required = false) @Valid TaskRequest request,
            @RequestPart(value = "files", required = false) MultipartFile[] files,
            @RequestPart(name = "delete_attachment_ids", required = false) Long[] deleteAttachmentIds) {
        TaskResponse updatedTask = taskService.updateTask(boardId, taskId, request, files, deleteAttachmentIds);
        return ResponseEntity.ok(updatedTask);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<TaskResponse> deleteTask(
            @PathVariable String boardId,
            @PathVariable Long taskId) {
        TaskResponse deletedTask = taskService.deleteTask(boardId, taskId);
        return ResponseEntity.ok(deletedTask);
    }
}