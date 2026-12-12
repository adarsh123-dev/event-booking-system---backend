
package com.incubyte.event_booking_system.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class EventImageService {

    private final Path uploadDirectory =
            Paths.get("uploads", "events").toAbsolutePath().normalize();

    public EventImageService() {
        try {
            Files.createDirectories(uploadDirectory);
        } catch (IOException e) {
            throw new RuntimeException("Could not create image upload directory", e);
        }
    }

    public String uploadImage(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select an event image");
        }

        String contentType = file.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed");
        }

        String originalFilename = StringUtils.cleanPath(
                file.getOriginalFilename() == null
                        ? "event-image"
                        : file.getOriginalFilename()
        );

        String extension = "";

        int dotIndex = originalFilename.lastIndexOf(".");

        if (dotIndex >= 0) {
            extension = originalFilename.substring(dotIndex).toLowerCase();
        }

        if (!extension.matches("\\.(jpg|jpeg|png|webp|gif)")) {
            throw new IllegalArgumentException("Unsupported image format");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("Image size must be below 5 MB");
        }

        String fileName = UUID.randomUUID() + extension;

        try {
            Path targetLocation = uploadDirectory.resolve(fileName).normalize();

            if (!targetLocation.startsWith(uploadDirectory)) {
                throw new IllegalArgumentException("Invalid image filename");
            }

            Files.copy(file.getInputStream(), targetLocation);

            return "/uploads/events/" + fileName;

        } catch (IOException e) {
            throw new RuntimeException("Could not save event image", e);
        }
    }
}