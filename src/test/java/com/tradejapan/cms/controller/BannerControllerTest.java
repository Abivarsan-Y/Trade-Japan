package com.tradejapan.cms.controller;

import com.tradejapan.common.exception.GlobalExceptionHandler;
import com.tradejapan.inventory.service.VehicleImageStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BannerControllerTest {

    @TempDir
    Path tempDir;

    @Test
    void uploadBannerImageStoresIntoBannersFolder() throws Exception {
        VehicleImageStorageService storageService = new VehicleImageStorageService(tempDir);
        BannerController controller = new BannerController(null, storageService);

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        byte[] pngBytes = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0x01};
        MockMultipartFile file = new MockMultipartFile("file", "hero.png", "image/png", pngBytes);

        mockMvc.perform(multipart("/api/banners/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value(org.hamcrest.Matchers.startsWith("/uploads/banners/")));
    }
}
