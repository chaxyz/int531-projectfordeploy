package dev.ssi.two.backend.services.internal.task.impl;

import dev.ssi.two.backend.entities.internal.Attachment;
import dev.ssi.two.backend.entities.internal.Board;
import dev.ssi.two.backend.entities.internal.Task;
import dev.ssi.two.backend.exceptions.FileStorageException;
import dev.ssi.two.backend.exceptions.FileTooLargeException;
import dev.ssi.two.backend.repositories.internal.AttachmentRepository;
import dev.ssi.two.backend.repositories.internal.TaskRepository;
import dev.ssi.two.backend.services.internal.board.BoardAccessService;
import dev.ssi.two.backend.services.internal.board.BoardService;
import dev.ssi.two.backend.services.internal.task.AttachmentService;
import dev.ssi.two.backend.utils.Constant;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Getter
public class AttachmentServiceImpl implements AttachmentService {

    private final Path root;
    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final BoardService boardService;
    private final BoardAccessService boardAccessService;

    @Autowired
    public AttachmentServiceImpl(@Value("${file.upload-dir:uploads}") String uploadDir,
                                 AttachmentRepository attachmentRepository,
                                 TaskRepository taskRepository, BoardService boardService, BoardAccessService boardAccessService) {
        this.root = Paths.get(uploadDir);
        this.attachmentRepository = attachmentRepository;
        this.taskRepository = taskRepository;
        this.boardService = boardService;
        this.boardAccessService = boardAccessService;
        init();
    }

    @Override
    public void init() {
        try {
            if (!Files.exists(root)) {
                Files.createDirectories(root);
            }
        } catch (IOException e) {
            throw new FileStorageException("Could not initialize storage location");
        }
    }

    @Transactional
    @Override
    public Attachment saveAttachment(Task task, MultipartFile file) {
        validateTaskAttachmentLimit(task.getAttachments().size(), 1);
        validateFile(file);
        String filePath = saveFile(file, "tasks_files");
        Attachment attachment = createAttachment(file, filePath, task);
        return attachmentRepository.save(attachment);
    }

    @Transactional
    @Override
    public List<Attachment> saveAttachment(Task task, MultipartFile[] files, Long[] deleteAttachmentIds) {
        List<Attachment> attachments = new ArrayList<>(task.getAttachments());

        if (deleteAttachmentIds != null) {
            attachments.removeIf(attachment -> List.of(deleteAttachmentIds).contains(attachment.getId()));
        }

        int newFilesCount = files != null ? files.length : 0;
        validateTaskAttachmentLimit(attachments.size(), newFilesCount);

        if (files != null) {
            for (MultipartFile file : files) {
                validateFile(file);
                String filePath = saveFile(file, "tasks_files");
                attachments.add(createAttachment(file, filePath, task));
            }
        }

        return attachmentRepository.saveAll(attachments);
    }

    @Transactional
    @Override
    public Attachment deleteAttachment(Long attachmentId) {
        Attachment attachment = getAttachmentById(attachmentId);
        deleteFile(attachment.getFilePath());
        attachmentRepository.delete(attachment);
        return attachment;
    }

    @Transactional
    @Override
    public List<Attachment> deleteAttachments(List<Long> attachmentIds) {
        List<Attachment> attachments = attachmentRepository.findAllById(attachmentIds);
        attachments.forEach(attachment -> deleteFile(attachment.getFilePath()));
        attachmentRepository.deleteAll(attachments);
        return attachments;
    }

    @Override
    public ResponseEntity<Resource> previewAttachment(Long attachmentId) {
        return serveFile(attachmentId, false);
    }

    @Override
    public ResponseEntity<Resource> downloadAttachment(Long attachmentId) {
        return serveFile(attachmentId, true);
    }

    // Private Helper Methods
    private void validateTaskAttachmentLimit(int currentCount, int newCount) {
        int totalAttachments = currentCount + newCount;
        if (totalAttachments > Constant.TASK_FILES_LIMIT) {
            throw new FileStorageException("Task cannot have more than " + Constant.TASK_FILES_LIMIT + " attachments.");
        }
    }

    private void validateFile(MultipartFile file) {
        if (file.getSize() > Constant.TASK_FILE_SIZE_LIMIT) {
            throw new FileTooLargeException("File size exceeds the limit of " + Constant.TASK_FILE_SIZE_LIMIT + " bytes.");
        }
    }

    private String saveFile(MultipartFile file, String subDir) {
        try {
            Path targetDir = root.resolve(subDir);
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }

            String originalFilename = Optional.ofNullable(file.getOriginalFilename())
                    .map(name -> name.replaceAll("\\s+", "_"))
                    .orElse(UUID.randomUUID().toString());
            String uniqueFilename = System.currentTimeMillis() + "_" + originalFilename;
            Path filePath = targetDir.resolve(uniqueFilename);

            Files.copy(file.getInputStream(), filePath);
            return filePath.toString();
        } catch (IOException e) {
            throw new FileStorageException("Failed to store file: " + file.getOriginalFilename());
        }
    }

    private void deleteFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            if (Files.exists(path)) {
                Files.delete(path);
            }
        } catch (IOException e) {
            throw new FileStorageException("Failed to delete file: " + filePath);
        }
    }

    private Attachment createAttachment(MultipartFile file, String filePath, Task task) {
        return Attachment.builder()
                .filename(file.getOriginalFilename())
                .filePath(filePath)
                .size(file.getSize())
                .task(task)
                .build();
    }

    private ResponseEntity<Resource> serveFile(Long attachmentId, boolean isDownload) {
        Attachment attachment = getAttachmentById(attachmentId);
        Task task = attachment.getTask();
        Board board = task.getBoard();
        boardAccessService.canViewBoard(board);

        Path filePath = Paths.get(attachment.getFilePath());

        try {
            if (!Files.exists(filePath)) {
                throw new FileStorageException("File not found with ID: " + attachmentId);
            }

            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new FileStorageException("Cannot access file with ID: " + attachmentId);
            }

            HttpHeaders headers = new HttpHeaders();
            String contentType;
            if (isDownload) {
                String encodedFilename = URLEncoder.encode(attachment.getFilename(), StandardCharsets.UTF_8)
                        .replace("+", "%20");
                headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFilename);
                contentType = "application/octet-stream";
            } else {
                contentType = Files.probeContentType(filePath);
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }
            }
            headers.add(HttpHeaders.CONTENT_TYPE, contentType);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(resource);

        } catch (IOException e) {
            throw new FileStorageException("Failed to serve file with ID: " + attachmentId);
        }
    }

    private Attachment getAttachmentById(Long attachmentId) {
        return attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new FileStorageException("Attachment not found with ID: " + attachmentId));
    }
}