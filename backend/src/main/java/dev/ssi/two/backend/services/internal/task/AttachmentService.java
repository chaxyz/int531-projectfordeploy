package dev.ssi.two.backend.services.internal.task;

import dev.ssi.two.backend.entities.internal.Attachment;
import dev.ssi.two.backend.entities.internal.Task;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface AttachmentService {
    void init();

    Attachment saveAttachment(Task task, MultipartFile file) throws IOException;

    List<Attachment> saveAttachment(Task task, MultipartFile[] files, Long[] attachmentIds);

    Attachment deleteAttachment(Long attachmentId);

    List<Attachment> deleteAttachments(List<Long> attachmentIds);

    ResponseEntity<Resource> previewAttachment(Long attachmentId);

    ResponseEntity<Resource> downloadAttachment(Long attachmentId);
}
