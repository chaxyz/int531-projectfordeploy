package dev.ssi.two.backend.services.internal.task.impl;

import dev.ssi.two.backend.dtos.task.TaskDetails;
import dev.ssi.two.backend.dtos.task.TaskRequest;
import dev.ssi.two.backend.dtos.task.TaskResponse;
import dev.ssi.two.backend.entities.internal.Attachment;
import dev.ssi.two.backend.entities.internal.Board;
import dev.ssi.two.backend.entities.internal.Task;
import dev.ssi.two.backend.entities.internal.TaskStatus;
import dev.ssi.two.backend.exceptions.NotFoundException;
import dev.ssi.two.backend.repositories.internal.TaskRepository;
import dev.ssi.two.backend.repositories.internal.TaskStatusRepository;
import dev.ssi.two.backend.services.external.UserService;
import dev.ssi.two.backend.services.internal.board.BoardAccessService;
import dev.ssi.two.backend.services.internal.board.BoardService;
import dev.ssi.two.backend.services.internal.task.AttachmentService;
import dev.ssi.two.backend.services.internal.task.TaskService;
import dev.ssi.two.backend.utils.ErrorMessage;
import dev.ssi.two.backend.utils.Validator;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final BoardService boardService;
    private final BoardAccessService boardAccessService;
    private final AttachmentService attachmentService;
    private final UserService userService;
    private final TaskStatusRepository taskStatusRepository;
    private final ModelMapper modelMapper;

    @Override
    public List<TaskResponse> getTasks(String boardId, String[] sortBy, String[] sortDirection, String[] filterStatuses) {
        Board board = boardService.getBoardById(boardId);
        boardAccessService.canViewBoard(board);

        List<Sort.Order> orders = buildSortOrders(sortBy, sortDirection);

        List<Task> tasks = (filterStatuses == null || filterStatuses.length == 0)
                ? taskRepository.findAllByBoardId(boardId, Sort.by(orders))
                : taskRepository.findByBoardIdAndStatus_NameIn(boardId, List.of(filterStatuses), Sort.by(orders));

        return tasks.stream().map(this::convertToDto).toList();
    }

    @Override
    public TaskDetails getTaskDetails(String boardId, Long taskId) {
        Board board = boardService.getBoardById(boardId);
        boardAccessService.canViewBoard(board);

        Task task = getTaskById(taskId);
        return modelMapper.map(task, TaskDetails.class);
    }

    @Transactional
    @Override
    public TaskResponse createTask(String boardId, TaskRequest request) {
        Validator.validateNotNull(request, ErrorMessage.BAD_REQUEST);

        String userId = userService.getAuthenticatedUser().getOid();
        Board board = boardService.getBoardById(boardId);
        boardAccessService.canEditBoard(board);

        Task task = modelMapper.map(request, Task.class);
        task.setId(null);
        task.setOwnerId(userId);
        task.setBoard(board);

        TaskStatus taskStatus = resolveTaskStatus(boardId, request.getStatusId());
        task.setStatus(taskStatus);

        return convertToDto(taskRepository.save(task));
    }

    @Transactional
    @Override
    public TaskResponse updateTask(String boardId, Long taskId, TaskRequest request, MultipartFile[] files, Long[] deleteAttachmentIds) {
        Validator.validateNotNull(request, ErrorMessage.BAD_REQUEST);

        Board board = boardService.getBoardById(boardId);
        boardAccessService.canEditBoard(board);

        Task task = getTaskById(taskId);
        TaskStatus taskStatus = resolveTaskStatus(boardId, request.getStatusId());

        updateTaskFields(task, request, taskStatus);
        updateAttachments(task, files, deleteAttachmentIds);

        return convertToDto(taskRepository.save(task));
    }

    @Transactional
    @Override
    public TaskResponse deleteTask(String boardId, Long taskId) {
        Board board = boardService.getBoardById(boardId);
        boardAccessService.canEditBoard(board);

        Task task = getTaskById(taskId);
        taskRepository.delete(task);

        return convertToDto(task);
    }

    private TaskStatus resolveTaskStatus(String boardId, Long statusId) {
        return Optional.ofNullable(statusId)
                .flatMap(id -> taskStatusRepository.findByIdAndBoardId(id, boardId))
                .or(() -> taskStatusRepository.findFirstByDefaultStatusTrueAndBoardId(boardId))
                .orElseThrow(() -> new NotFoundException(ErrorMessage.DEFAULT_STATUS_NOT_FOUND.getMessage()));
    }

    private void updateTaskFields(Task task, TaskRequest request, TaskStatus taskStatus) {
        task.setTitle(Optional.ofNullable(request.getTitle()).orElse(task.getTitle()));
        task.setDescription(Optional.ofNullable(request.getDescription()).orElse(task.getDescription()));
        task.setAssignees(Optional.ofNullable(request.getAssignees()).orElse(task.getAssignees()));
        task.setStatus(taskStatus);
    }

    private void updateAttachments(Task task, MultipartFile[] files, Long[] deleteAttachmentIds) {
        if (files != null || deleteAttachmentIds != null) {
            List<Attachment> newAttachments = attachmentService.saveAttachment(task, files, deleteAttachmentIds);
            task.getAttachments().clear();
            task.getAttachments().addAll(newAttachments);
        }
    }

    private List<Sort.Order> buildSortOrders(String[] sortBy, String[] sortDirection) {
        if (sortBy == null || sortBy.length == 0) {
            return List.of(new Sort.Order(Sort.Direction.ASC, "createdOn"));
        }
        List<Sort.Order> orders = new ArrayList<>();
        for (int i = 0; i < sortBy.length; i++) {
            orders.add(new Sort.Order(Sort.Direction.fromString(sortDirection[i]), sortBy[i]));
        }
        return orders;
    }

    private TaskResponse convertToDto(Task task) {
        return modelMapper.map(task, TaskResponse.class);
    }

    @Override
    public Task getTaskById(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.TASK_NOT_FOUND.getMessage()));
    }
}
