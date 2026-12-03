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
import java.util.UUID;

/** Validates and stores uploaded vehicle images on disk under uploads/vehicles/. */
@Service
public class VehicleImageStorageService {

    private static final long MAX_IMAGE_SIZE = 5L * 1024L * 1024L;
    private final Path imageDirectory;

    @Autowired
    public VehicleImageStorageService() {
        this(Paths.get("uploads", "vehicles"));
    }

    public VehicleImageStorageService(Path imageDirectory) {
        this.imageDirectory = imageDirectory.toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.imageDirectory);
        } catch (IOException ex) {
            throw new RuntimeException("Could not create vehicle image directory", ex);
        }
    }

    /** Validates an uploaded image (JPEG, PNG, or WEBP up to 5 MB) and returns its public URL path. */
    public String store(MultipartFile file) {
        String ext = detectImageExtension(file);
        String filename = UUID.randomUUID() + "." + ext;
        Path target = imageDirectory.resolve(filename).normalize();
        if (!target.startsWith(imageDirectory)) {
            throw new IllegalArgumentException("Invalid image target path");
        }
        try (InputStream input = file.getInputStream()) {
            Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new RuntimeException("Could not save vehicle image", ex);
        }
        return "/uploads/vehicles/" + filename;
    }

    private String detectImageExtension(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is required");
        }
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new IllegalArgumentException("Vehicle image must be 5 MB or smaller");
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
