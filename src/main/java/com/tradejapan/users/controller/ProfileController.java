package com.tradejapan.users.controller;

import com.tradejapan.users.dto.ChangePasswordRequest;
import com.tradejapan.users.dto.DeactivateAccountRequest;
import com.tradejapan.users.dto.UpdatePreferencesRequest;
import com.tradejapan.users.dto.UpdateProfileRequest;
import com.tradejapan.users.model.User;
import com.tradejapan.users.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<User> getProfile(Authentication authentication) {
        return ResponseEntity.ok(profileService.getProfile(authentication.getName()));
    }

    @PutMapping
    public ResponseEntity<User> updateProfile(@Valid @RequestBody UpdateProfileRequest request,
                                              Authentication authentication) {
        return ResponseEntity.ok(profileService.updateProfile(authentication.getName(), request));
    }

    @PutMapping("/password")
    public ResponseEntity<Map<String, String>> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                                              Authentication authentication) {
        profileService.changePassword(authentication.getName(), request);
        return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
    }

    @PutMapping("/preferences")
    public ResponseEntity<User> updatePreferences(@Valid @RequestBody UpdatePreferencesRequest request,
                                                  Authentication authentication) {
        return ResponseEntity.ok(profileService.updatePreferences(authentication.getName(), request));
    }

    @PostMapping("/deactivate")
    public ResponseEntity<Map<String, String>> deactivateAccount(@RequestBody DeactivateAccountRequest request,
                                                                 Authentication authentication) {
        profileService.deactivateAccount(authentication.getName(), request);
        return ResponseEntity.ok(Map.of("message", "Your account has been deactivated."));
    }
}
