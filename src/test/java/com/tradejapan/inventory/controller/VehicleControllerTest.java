package com.tradejapan.inventory.controller;

import com.tradejapan.common.exception.GlobalExceptionHandler;
import com.tradejapan.inventory.model.Vehicle;
import com.tradejapan.inventory.service.VehicleImageStorageService;
import com.tradejapan.inventory.service.VehicleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.file.Path;
import java.util.List;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class VehicleControllerTest {

    @TempDir
    Path tempDir;

    @Test
    void uploadImagesStoresRealFilesInsteadOfPlaceholders() throws Exception {
        VehicleService vehicleService = mock(VehicleService.class);
        VehicleImageStorageService storageService = new VehicleImageStorageService(tempDir);
        VehicleController controller = new VehicleController(vehicleService, storageService);

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        Vehicle saved = new Vehicle();
        saved.setVehicleId(1);
        when(vehicleService.addImages(eq(1), anyList())).thenReturn(saved);

        byte[] pngBytes = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0x01};
        MockMultipartFile file = new MockMultipartFile("files", "front.png", "image/png", pngBytes);

        mockMvc.perform(multipart("/api/admin/vehicles/1/images").file(file))
                .andExpect(status().isOk());

        verify(vehicleService).addImages(eq(1), argThat((List<String> urls) ->
                urls.size() == 1
                        && urls.get(0).startsWith("/uploads/vehicles/")
                        && !urls.get(0).contains("picsum.photos")));
    }

    @Test
    void uploadImagesRejectsInvalidFileContent() throws Exception {
        VehicleService vehicleService = mock(VehicleService.class);
        VehicleImageStorageService storageService = new VehicleImageStorageService(tempDir);
        VehicleController controller = new VehicleController(vehicleService, storageService);

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        MockMultipartFile badFile = new MockMultipartFile("files", "bad.png", "image/png", "plain-text".getBytes());

        mockMvc.perform(multipart("/api/admin/vehicles/1/images").file(badFile))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(vehicleService);
    }

    @Test
    void uploadDraftImagesReturnsUploadedUrlsBeforeVehicleSave() throws Exception {
        VehicleService vehicleService = mock(VehicleService.class);
        VehicleImageStorageService storageService = new VehicleImageStorageService(tempDir);
        VehicleController controller = new VehicleController(vehicleService, storageService);

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        byte[] pngBytes = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0x01};
        MockMultipartFile file = new MockMultipartFile("files", "draft.png", "image/png", pngBytes);

        mockMvc.perform(multipart("/api/admin/vehicles/images/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.urls[0]").value(org.hamcrest.Matchers.startsWith("/uploads/vehicles/")));

        verifyNoInteractions(vehicleService);
    }
}
