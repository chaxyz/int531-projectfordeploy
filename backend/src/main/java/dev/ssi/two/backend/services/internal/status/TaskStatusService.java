package dev.ssi.two.backend.services.internal.status;

import dev.ssi.two.backend.dtos.status.StatusDetails;
import dev.ssi.two.backend.dtos.status.StatusRequest;
import dev.ssi.two.backend.dtos.status.StatusResponse;
import dev.ssi.two.backend.entities.internal.TaskStatus;

import java.util.List;

public interface TaskStatusService {
    List<StatusResponse> getStatuses(String boardId);

    TaskStatus getStatusById(Long statusId);

    StatusDetails getStatusDetails(String boardId, Long statusId);

    StatusResponse createStatus(String boardId, StatusRequest request);

    StatusResponse updateStatus(String boardId, Long statusId, StatusRequest request);

    StatusResponse deleteStatus(String boardId, Long statusId);

    StatusResponse deleteStatusWithTransfer(String boardId, Long statusId, Long replacementStatusId);
}
