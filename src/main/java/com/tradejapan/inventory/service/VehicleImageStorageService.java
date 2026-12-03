package com.tradejapan.inventory.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/** Validates and stores uploaded images on disk under uploads/<folder>/. */
@Service
public class VehicleImageStorageService {

    private static final long MAX_IMAGE_SIZE = 5L * 1024L * 1024L;
    private static final Set<String> ALLOWED_FOLDERS = Set.of("vehicles", "banners");

    private final Path uploadRoot;

    @Autowired
    public VehicleImageStorageService() {
        this(Paths.get("uploads"));
    }

    public VehicleImageStorageService(Path uploadRoot) {
        this.uploadRoot = uploadRoot.toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadRoot);
        } catch (IOException ex) {
            throw new RuntimeException("Could not create upload directory", ex);
        }
    }

    /** Validates and stores a vehicle image, returning its public URL path. */
    public String store(MultipartFile file) {
        return store(file, "vehicles");
    }

    /** Validates an uploaded image (JPEG, PNG, or WEBP up to 5 MB) into the chosen upload folder. */
    public String store(MultipartFile file, String folder) {
        if (folder == null || !ALLOWED_FOLDERS.contains(folder)) {
            throw new IllegalArgumentException("Unsupported upload folder");
        }
        String ext = detectImageExtension(file);
        String filename = UUID.randomUUID() + "." + ext;

        // Tests may pass a temp directory directly without subdirectories; create folder if using uploads root.
        Path folderDir = uploadRoot.resolve(folder).normalize();
        if (!folderDir.startsWith(uploadRoot)) {
            throw new IllegalArgumentException("Invalid upload folder path");
        }
        try {
            Files.createDirectories(folderDir);
        } catch (IOException ex) {
            throw new RuntimeException("Could not create image folder", ex);
        }

        Path target = folderDir.resolve(filename).normalize();
        if (!target.startsWith(folderDir)) {
            throw new IllegalArgumentException("Invalid image target path");
        }
        try (InputStream input = file.getInputStream()) {
            Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new RuntimeException("Could not save image", ex);
        }
        return "/uploads/" + folder + "/" + filename;
    }

    private String detectImageExtension(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is required");
        }
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new IllegalArgumentException("Image must be 5 MB or smaller");
        }
        try (InputStream input = file.getInputStream()) {
            byte[] header = input.readNBytes(12);
            if (isJpeg(header)) return "jpg";
            if (isPng(header)) return "png";
            if (isWebp(header)) return "webp";
            throw new IllegalArgumentException("Only JPEG, PNG, or WEBP images can be uploaded");
        } catch (IOException ex) {
            throw new IllegalArgumentException("Could not read uploaded image", ex);
        }
    }

    private boolean isJpeg(byte[] b) {
        return b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
    }

    private boolean isPng(byte[] b) {
        return b.length >= 8
                && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && (b[4] & 0xFF) == 0x0D && (b[5] & 0xFF) == 0x0A
                && (b[6] & 0xFF) == 0x1A && (b[7] & 0xFF) == 0x0A;
    }

    private boolean isWebp(byte[] b) {
        return b.length >= 12
                && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
    }
}
