package dev.ssi.two.backend.repositories.internal;

import dev.ssi.two.backend.entities.internal.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskStatusRepository extends JpaRepository<TaskStatus, Long> {
    List<TaskStatus> findAllByBoardId(String boardId);

    boolean existsByNameAndBoardId(String name, String boardId);

    Optional<TaskStatus> findFirstByDefaultStatusTrueAndBoardId(String boardId);

    Optional<TaskStatus> findByIdAndBoardId(Long id, String boardId);

    void deleteAllByBoardId(String boardId);
}
