package com.classroom.config;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Getter;

public class FileUploadUtil {

    private static final String PROJECT_UPLOADS_DIR =
            "c:/Users/Admin/Documents/OJT-23/classroom-pj-workspace/classroom-mvc/src/main/webapp/uploads";

    @Getter
    @AllArgsConstructor
    public static class UploadedFileInfo {
        private final String fileName;
        private final String fileUrl;
        private final String fileType;
    }

    public static UploadedFileInfo saveFile(MultipartFile file, HttpServletRequest request) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.trim().isEmpty()) {
            originalName = "attachment";
        } else {
            originalName = Paths.get(originalName).getFileName().toString();
        }

        String safeName = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String storedFileName = UUID.randomUUID().toString().substring(0, 8) + "_" + safeName;
        String fileType = extractFileType(originalName, file.getContentType());

        try {
            // 1. Save to the deployed Tomcat webapp /uploads folder so it is immediately downloadable
            String realUploadsPath = request.getServletContext().getRealPath("/uploads");
            Path targetPath = null;
            if (realUploadsPath != null) {
                File uploadDir = new File(realUploadsPath);
                if (!uploadDir.exists()) {
                    uploadDir.mkdirs();
                }
                targetPath = Paths.get(realUploadsPath, storedFileName);
                Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            }

            // 2. Also mirror to project src/main/webapp/uploads so uploaded files survive Tomcat redeploys
            File projectDir = new File(PROJECT_UPLOADS_DIR);
            if (!projectDir.exists()) {
                projectDir.mkdirs();
            }
            Path projectFilePath = Paths.get(PROJECT_UPLOADS_DIR, storedFileName);
            if (targetPath != null && Files.exists(targetPath)) {
                Files.copy(targetPath, projectFilePath, StandardCopyOption.REPLACE_EXISTING);
            } else {
                Files.copy(file.getInputStream(), projectFilePath, StandardCopyOption.REPLACE_EXISTING);
            }

            return new UploadedFileInfo(originalName, "/uploads/" + storedFileName, fileType);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store uploaded file: " + originalName, e);
        }
    }

    private static String extractFileType(String fileName, String contentType) {
        int dotIdx = fileName.lastIndexOf('.');
        if (dotIdx >= 0 && dotIdx < fileName.length() - 1) {
            return fileName.substring(dotIdx + 1).toUpperCase();
        }
        if (contentType != null && !contentType.isEmpty()) {
            return contentType.toUpperCase();
        }
        return "FILE";
    }
}
