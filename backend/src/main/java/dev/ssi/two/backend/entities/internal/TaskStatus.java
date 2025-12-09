package dev.ssi.two.backend.entities.internal;

import dev.ssi.two.backend.dtos.status.StatusResponse;
import dev.ssi.two.backend.utils.Constant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;
import java.util.Set;

@Entity
@Table(
        name = "task_statuses",
        uniqueConstraints = @UniqueConstraint(columnNames = {"name", "board_id"})
)
@EntityListeners(AuditingEntityListener.class)

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    @CreatedDate
    @Column(name = "created_on", nullable = false, updatable = false)
    private Date createdOn;

    @LastModifiedDate
    @Column(name = "updated_on", nullable = false)
    private Date updatedOn;

    @Column(name = "name", length = Constant.STATUS_NAME_LIMIT, nullable = false)
    private String name;

    @Column(name = "description", length = Constant.STATUS_DESCRIPTION_LIMIT)
    private String description;

    @Column(name = "color", length = Constant.STATUS_COLOR_LIMIT, nullable = false)
    private String color = "#000000";

    @Column(name = "is_default", nullable = false)
    private boolean defaultStatus = false;

    @Column(name = "is_modifiable", nullable = false)
    private boolean modifiable = true;

    @OneToMany(mappedBy = "status", fetch = FetchType.LAZY)
    private Set<Task> tasks;

    @ManyToOne
    @JoinColumn(name = "board_id", nullable = false)
    private Board board;

    public TaskStatus(String name, boolean defaultStatus, boolean modifiable, String color, Board board) {
        this.name = name;
        this.defaultStatus = defaultStatus;
        this.modifiable = modifiable;
        this.color = color;
        this.board = board;
    }

    public void setName(String name) {
        if (name == null) {
            this.name = null;
            return;
        }
        this.name = name.trim();
    }

    public void setDescription(String description) {
        if (description == null) {
            this.description = null;
            return;
        }
        this.description = description.trim();
    }

    public void setColor(String color) {
        if (color == null) {
            this.color = "#000000";
            return;
        }
        this.color = color.trim();
    }

    public StatusResponse toResponse() {
        StatusResponse response = new StatusResponse();
        response.setId(id);
        response.setBoardId(board.getId());
        response.setName(name);
        response.setDescription(description);
        response.setColor(color);
        response.setModifiable(modifiable);
        return response;
    }
}
