package com.education.feedbacksystem.storage.service;

import com.education.feedbacksystem.common.exception.BadRequestException;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "png", "jpg", "jpeg", "doc", "docx", "txt"
    );

    @Value("${app.storage.upload-dir}")
    private String uploadDir;

    private Path uploadPath;

    @PostConstruct
    public void init() {
        try {
            uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not initialize upload directory.", ex);
        }
    }

    public String storeComplaintAttachment(MultipartFile file, UUID complaintId) {
        validate(file);

        String originalName = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = extractExtension(originalName);
        String storedName = complaintId + "-" + UUID.randomUUID() + "." + extension;

        Path target = uploadPath.resolve(storedName);
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store file.", ex);
        }

        return target.toString();
    }

    public void deleteIfExists(String fileUrl) {
        if (!StringUtils.hasText(fileUrl)) {
            return;
        }

        try {
            Files.deleteIfExists(Paths.get(fileUrl));
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to delete stored file.", ex);
        }
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Attachment file is required.");
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename());
        if (!StringUtils.hasText(originalName)) {
            throw new BadRequestException("Attachment file name is invalid.");
        }

        String extension = extractExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new BadRequestException("Unsupported attachment type.");
        }
    }

    private String extractExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot < 0 || lastDot == fileName.length() - 1) {
            throw new BadRequestException("Attachment must have a valid file extension.");
        }
        return fileName.substring(lastDot + 1);
    }
}
