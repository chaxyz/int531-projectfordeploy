package dev.ssi.two.backend.repositories.internal;

import dev.ssi.two.backend.entities.internal.Task;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findAllByBoardId(String boardId, Sort sort);

    List<Task> findByBoardIdAndStatus_NameIn(String boardId, List<String> statusNames, Sort sort);

    int countByStatusId(Long statusId);

    @Modifying
    @Query("UPDATE Task t SET t.status.id = :replacementStatusId WHERE t.status.id = :id")
    void updateStatusId(Long id, Long replacementStatusId);

    void deleteAllByBoardId(String boardId);
}
