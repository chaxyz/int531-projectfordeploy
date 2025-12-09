package dev.ssi.two.backend.services.internal.task;

import dev.ssi.two.backend.dtos.task.TaskDetails;
import dev.ssi.two.backend.dtos.task.TaskRequest;
import dev.ssi.two.backend.dtos.task.TaskResponse;
import dev.ssi.two.backend.entities.internal.Task;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface TaskService {

    List<TaskResponse> getTasks(String boardId, String[] sortBy, String[] sortDirection, String[] filterStatuses);

    Task getTaskById(Long taskId);

    TaskDetails getTaskDetails(String boardId, Long taskId);

    TaskResponse createTask(String boardId, TaskRequest request);

    TaskResponse updateTask(String boardId, Long taskId, TaskRequest request, MultipartFile[] files, Long[] deleteAttachmentIds);

    TaskResponse deleteTask(String boardId, Long taskId);
}
