package com.tradejapan.cms.controller;

import com.tradejapan.cms.dto.BannerRequest;
import com.tradejapan.cms.service.BannerService;
import com.tradejapan.inventory.service.VehicleImageStorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/banners")
public class BannerController {

    private final BannerService bannerService;
    private final VehicleImageStorageService imageStorageService;

    public BannerController(BannerService bannerService, VehicleImageStorageService imageStorageService) {
        this.bannerService = bannerService;
        this.imageStorageService = imageStorageService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadBannerImage(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(Map.of("url", imageStorageService.store(file, "banners")));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getBanners() {
        return ResponseEntity.ok(bannerService.getGroupedBanners());
    }

    @PostMapping
    public ResponseEntity<?> addBanner(@RequestBody BannerRequest request) {
        try {
            return ResponseEntity.ok(bannerService.addBanner(request));
        } catch (IllegalArgumentException ex) {
            // plain text, because dashboard.html shows it directly in a toast
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBanner(@PathVariable Long id, @RequestBody BannerRequest request) {
        try {
            return ResponseEntity.ok(bannerService.updateBanner(id, request));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBanner(@PathVariable Long id) {
        bannerService.deleteBanner(id);
        return ResponseEntity.ok("Deleted");
    }
}