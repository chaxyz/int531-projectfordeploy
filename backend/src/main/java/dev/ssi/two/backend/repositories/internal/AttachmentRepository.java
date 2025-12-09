package dev.ssi.two.backend.repositories.internal;

import dev.ssi.two.backend.entities.internal.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
}
