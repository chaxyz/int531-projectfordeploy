package dev.ssi.two.backend.services.internal.status.impl;

import dev.ssi.two.backend.dtos.status.StatusDetails;
import dev.ssi.two.backend.dtos.status.StatusRequest;
import dev.ssi.two.backend.dtos.status.StatusResponse;
import dev.ssi.two.backend.entities.internal.Board;
import dev.ssi.two.backend.entities.internal.TaskStatus;
import dev.ssi.two.backend.exceptions.BadRequestException;
import dev.ssi.two.backend.exceptions.ExistsException;
import dev.ssi.two.backend.exceptions.NotFoundException;
import dev.ssi.two.backend.repositories.internal.TaskRepository;
import dev.ssi.two.backend.repositories.internal.TaskStatusRepository;
import dev.ssi.two.backend.services.internal.board.BoardAccessService;
import dev.ssi.two.backend.services.internal.board.BoardService;
import dev.ssi.two.backend.services.internal.status.TaskStatusService;
import dev.ssi.two.backend.utils.ErrorMessage;
import dev.ssi.two.backend.utils.Validator;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskStatusServiceImpl implements TaskStatusService {
    private final TaskStatusRepository taskStatusRepository;
    private final TaskRepository taskRepository;
    private final BoardService boardService;
    private final BoardAccessService boardAccessService;
    private final ModelMapper modelMapper;

    @Override
    public List<StatusResponse> getStatuses(String boardId) {
        Board board = boardService.getBoardById(boardId);
        boardAccessService.canViewBoard(board);

        List<TaskStatus> statuses = taskStatusRepository.findAllByBoardId(boardId);
        return statuses.stream().map(this::convertToDto).toList();
    }

    @Override
    public TaskStatus getStatusById(Long statusId) {
        return taskStatusRepository.findById(statusId).orElseThrow(() -> new NotFoundException(ErrorMessage.STATUS_NOT_FOUND.getMessage()));
    }

    @Override
    public StatusDetails getStatusDetails(String boardId, Long statusId) {
        Board board = boardService.getBoardById(boardId);
        boardAccessService.canViewBoard(board);

        TaskStatus status = getStatusById(statusId);
        StatusDetails statusDetails = modelMapper.map(status, StatusDetails.class);
        statusDetails.setTaskCount(taskRepository.countByStatusId(statusId));
        return statusDetails;
    }

    @Transactional
    @Override
    public StatusResponse createStatus(String boardId, StatusRequest request) {
        Validator.validateNotNull(request, ErrorMessage.BAD_REQUEST);

        Board board = boardService.getBoardById(boardId);
        boardAccessService.canEditBoard(board);

        boolean exists = taskStatusRepository.existsByNameAndBoardId(request.getName(), boardId);
        if (exists) throw new ExistsException(ErrorMessage.STATUS_EXISTS.getMessage());

        TaskStatus status = modelMapper.map(request, TaskStatus.class);
        status.setBoard(board);

        TaskStatus savedStatus = taskStatusRepository.save(status);
        return convertToDto(savedStatus);
    }

    @Transactional
    @Override
    public StatusResponse updateStatus(String boardId, Long statusId, StatusRequest request) {
        Validator.validateNotNull(request, ErrorMessage.BAD_REQUEST);

        Board board = boardService.getBoardById(boardId);
        boardAccessService.canEditBoard(board);

        TaskStatus status = getStatusById(statusId);
        modelMapper.map(request, status);

        TaskStatus updatedStatus = taskStatusRepository.save(status);
        return convertToDto(updatedStatus);
    }

    @Transactional
    @Override
    public StatusResponse deleteStatus(String boardId, Long statusId) {
        Board board = boardService.getBoardById(boardId);
        boardAccessService.canEditBoard(board);

        TaskStatus status = getStatusById(statusId);
        if (status.isDefaultStatus() || !status.isModifiable())
            throw new BadRequestException(ErrorMessage.STATUS_NOT_MODIFIABLE.getMessage());

        int taskCount = taskRepository.countByStatusId(statusId);
        if (taskCount > 0) throw new ExistsException(ErrorMessage.STATUS_TASKS_EXIST.getMessage());

        taskStatusRepository.delete(status);
        return convertToDto(status);
    }

    @Transactional
    @Override
    public StatusResponse deleteStatusWithTransfer(String boardId, Long statusId, Long replacementStatusId) {
        Board board = boardService.getBoardById(boardId);
        boardAccessService.canEditBoard(board);

        TaskStatus status = getStatusById(statusId);
        if (status.isDefaultStatus() || !status.isModifiable())
            throw new BadRequestException(ErrorMessage.STATUS_NOT_MODIFIABLE.getMessage());

        TaskStatus replacementTaskStatus = taskStatusRepository.findByIdAndBoardId(replacementStatusId, boardId)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.STATUS_NOT_FOUND.getMessage()));

        taskRepository.updateStatusId(statusId, replacementTaskStatus.getId());
        taskStatusRepository.delete(status);
        return convertToDto(status);
    }

    private StatusResponse convertToDto(TaskStatus taskStatus) {
        return modelMapper.map(taskStatus, StatusResponse.class);
    }
}
