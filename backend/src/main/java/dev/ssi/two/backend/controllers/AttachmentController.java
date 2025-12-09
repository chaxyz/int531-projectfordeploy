package dev.ssi.two.backend.controllers;

import dev.ssi.two.backend.services.internal.task.AttachmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v3/attachments")
@RequiredArgsConstructor
public class AttachmentController {
    private final AttachmentService attachmentService;

    @GetMapping("/{attachmentId}/preview")
    public ResponseEntity<Resource> previewAttachment(@PathVariable Long attachmentId) {
        return attachmentService.previewAttachment(attachmentId);
    }
}