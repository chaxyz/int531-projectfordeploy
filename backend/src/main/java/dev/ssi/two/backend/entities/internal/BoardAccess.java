package dev.ssi.two.backend.entities.internal;

import dev.ssi.two.backend.models.AccessLevel;
import dev.ssi.two.backend.models.BoardAccessStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;

@Entity
@Table(name = "board_access")
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@IdClass(BoardAccessId.class)
public class BoardAccess {
    @Id
    @Column(name = "oid", updatable = false, nullable = false)
    private String oid;

    @Id
    @Column(name = "board_id", nullable = false)
    private String boardId;

    @CreatedDate
    @Column(name = "added_on", nullable = false, updatable = false)
    private Date addedOn;

    @LastModifiedDate
    @Column(name = "updated_on", nullable = false)
    private Date updatedOn;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_level", nullable = false)
    private AccessLevel accessLevel = AccessLevel.READ;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BoardAccessStatus status = BoardAccessStatus.PENDING;
}
