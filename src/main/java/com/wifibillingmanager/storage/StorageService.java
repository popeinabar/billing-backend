package com.wifibillingmanager.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;

@Service
public class StorageService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/png", "image/jpeg", "image/jpg"
    );
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg");
    private static final long MAX_SIZE_BYTES = 10 * 1024 * 1024;

    private final String rootPath;
    private final String cloudinaryUrl;

    public StorageService(String rootPath) {
        this(rootPath, "");
    }

    @Autowired
    public StorageService(
            @Value("${app.storage.path}") String rootPath,
            @Value("${CLOUDINARY_URL:}") String cloudinaryUrl
    ) {
        this.rootPath = rootPath;
        this.cloudinaryUrl = cloudinaryUrl;
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(resolve("logos"));
            Files.createDirectories(resolve("qr"));
            Files.createDirectories(resolve("invoices"));
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialise storage directories", e);
        }
    }

    public String saveImage(MultipartFile file, String subDir, String baseName) {
        validate(file);
        if (!cloudinaryUrl.isBlank()) {
            return CloudinaryImages.upload(cloudinaryUrl, file, subDir, baseName);
        }

        String extension = extractExtension(file.getOriginalFilename());
        Path target = resolve(subDir).resolve(baseName + "." + extension);

        try {
            Files.write(target, file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + target, e);
        }

        return target.toString();
    }

    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("File must not be empty");
        }

        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new InvalidFileException("File size exceeds the 10 MB limit");
        }

        String contentType = file.getContentType();
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String extension = extractExtension(originalName);

        if (!ALLOWED_CONTENT_TYPES.contains(contentType) || !ALLOWED_EXTENSIONS.contains(extension)) {
            throw new InvalidFileException("Only PNG, JPG and JPEG files are allowed");
        }
    }

    private String extractExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }

    private Path resolve(String subDir) {
        return Paths.get(rootPath).toAbsolutePath().resolve(subDir);
    }
}
