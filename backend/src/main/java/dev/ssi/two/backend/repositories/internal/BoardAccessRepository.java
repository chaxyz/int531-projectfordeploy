package dev.ssi.two.backend.repositories.internal;

import dev.ssi.two.backend.entities.internal.BoardAccess;
import dev.ssi.two.backend.entities.internal.BoardAccessId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BoardAccessRepository extends JpaRepository<BoardAccess, BoardAccessId> {

    boolean existsByBoardIdAndOid(String boardId, String oid);

    List<BoardAccess> findAllByBoardIdOrderByAddedOnAsc(String boardId);

    void deleteAllByBoardId(String boardId);
}
