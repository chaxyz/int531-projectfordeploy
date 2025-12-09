package dev.ssi.two.backend.entities.internal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.ssi.two.backend.dtos.task.AttachmentResponse;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Entity
@Table(name = "attachments")
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Attachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String filename;

    @Column(nullable = false, unique = true, name = "file_path")
    private String filePath;
    private long size;

    @JsonIgnore
    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "task_id", nullable = false)
    @ToString.Exclude
    private Task task;

    @PreRemove
    public void deleteFile() {
        if (filePath != null) {
            try {
                Path path = Paths.get(filePath);
                Files.deleteIfExists(path);
            } catch (IOException e) {
                throw new IllegalArgumentException("Could not delete the file at path: " + filePath, e);
            }
        }
    }

    public AttachmentResponse toResponse() {
        AttachmentResponse response = new AttachmentResponse();
        response.setId(id);
        response.setFilename(filename);
        response.setFilePath(filePath);
        response.setSize(size);
        return response;
    }
}