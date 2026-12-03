package com.tradejapan.inventory.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class VehicleImageStorageServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void storesValidPngAndJpegImages() {
        VehicleImageStorageService service = new VehicleImageStorageService(tempDir);

        byte[] pngBytes = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00};
        MockMultipartFile png = new MockMultipartFile("files", "car.png", "image/png", pngBytes);

        String pngUrl = service.store(png);
        assertTrue(pngUrl.startsWith("/uploads/vehicles/") && pngUrl.endsWith(".png"));
        String pngFilename = pngUrl.substring("/uploads/vehicles/".length());
        assertTrue(Files.exists(tempDir.resolve("vehicles").resolve(pngFilename)));

        byte[] jpgBytes = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10};
        MockMultipartFile jpg = new MockMultipartFile("files", "car.jpg", "image/jpeg", jpgBytes);

        String jpgUrl = service.store(jpg);
        assertTrue(jpgUrl.startsWith("/uploads/vehicles/") && jpgUrl.endsWith(".jpg"));
        String jpgFilename = jpgUrl.substring("/uploads/vehicles/".length());
        assertTrue(Files.exists(tempDir.resolve("vehicles").resolve(jpgFilename)));

        String bannerUrl = service.store(png, "banners");
        assertTrue(bannerUrl.startsWith("/uploads/banners/") && bannerUrl.endsWith(".png"));
        String bannerFilename = bannerUrl.substring("/uploads/banners/".length());
        assertTrue(Files.exists(tempDir.resolve("banners").resolve(bannerFilename)));

        assertThrows(IllegalArgumentException.class, () -> service.store(png, "../etc"));
    }

    @Test
    void rejectsEmptyOrSpoofedOrOversizedFiles() {
        VehicleImageStorageService service = new VehicleImageStorageService(tempDir);

        MockMultipartFile empty = new MockMultipartFile("files", "empty.png", "image/png", new byte[0]);
        assertThrows(IllegalArgumentException.class, () -> service.store(empty));

        MockMultipartFile spoofed = new MockMultipartFile("files", "fake.png", "image/png", "not-an-image".getBytes());
        assertThrows(IllegalArgumentException.class, () -> service.store(spoofed));

        byte[] oversized = new byte[5 * 1024 * 1024 + 1];
        oversized[0] = (byte) 0xFF;
        oversized[1] = (byte) 0xD8;
        oversized[2] = (byte) 0xFF;
        MockMultipartFile tooBig = new MockMultipartFile("files", "big.jpg", "image/jpeg", oversized);
        assertThrows(IllegalArgumentException.class, () -> service.store(tooBig));
    }
}
