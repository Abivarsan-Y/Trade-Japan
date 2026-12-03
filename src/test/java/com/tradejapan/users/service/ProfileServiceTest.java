package com.tradejapan.users.service;

import com.tradejapan.users.dto.ChangePasswordRequest;
import com.tradejapan.users.dto.DeactivateAccountRequest;
import com.tradejapan.users.dto.UpdatePreferencesRequest;
import com.tradejapan.users.dto.UpdateProfileRequest;
import com.tradejapan.users.model.AuthProvider;
import com.tradejapan.users.model.Role;
import com.tradejapan.users.model.User;
import com.tradejapan.users.model.UserStatus;
import com.tradejapan.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProfileServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private ProfileService profileService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        profileService = new ProfileService(userRepository, passwordEncoder);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void changePasswordVerifiesCurrentPasswordAndRejectsSamePassword() {
        User user = customer("buyer@example.com", passwordEncoder.encode("oldpass123"));
        when(userRepository.findByEmail("buyer@example.com")).thenReturn(Optional.of(user));

        assertThrows(IllegalArgumentException.class, () ->
                profileService.changePassword("buyer@example.com",
                        new ChangePasswordRequest("wrong", "newpass123", "newpass123")));

        assertThrows(IllegalArgumentException.class, () ->
                profileService.changePassword("buyer@example.com",
                        new ChangePasswordRequest("oldpass123", "oldpass123", "oldpass123")));

        profileService.changePassword("buyer@example.com",
                new ChangePasswordRequest("oldpass123", "newpass123", "newpass123"));
        assertTrue(passwordEncoder.matches("newpass123", user.getPassword()));
    }

    @Test
    void googleUserWithoutPasswordCanSetInitialPassword() {
        User googleUser = customer("g@example.com", null);
        googleUser.setAuthProvider(AuthProvider.GOOGLE);
        when(userRepository.findByEmail("g@example.com")).thenReturn(Optional.of(googleUser));

        assertFalse(googleUser.isHasPassword());
        profileService.changePassword("g@example.com",
                new ChangePasswordRequest(null, "initialPass1", "initialPass1"));
        assertTrue(googleUser.isHasPassword());
        assertTrue(passwordEncoder.matches("initialPass1", googleUser.getPassword()));
    }

    @Test
    void updatePreferencesValidatesCurrencyAndSavesSettings() {
        User user = customer("buyer@example.com", passwordEncoder.encode("secret123"));
        when(userRepository.findByEmail("buyer@example.com")).thenReturn(Optional.of(user));

        assertThrows(IllegalArgumentException.class, () ->
                profileService.updatePreferences("buyer@example.com",
                        new UpdatePreferencesRequest("Japan", "BTC", true, false)));

        User updated = profileService.updatePreferences("buyer@example.com",
                new UpdatePreferencesRequest(" Sri Lanka ", "jpy", false, true));
        assertEquals("Sri Lanka", updated.getPreferredCountry());
        assertEquals("JPY", updated.getPreferredCurrency());
        assertFalse(updated.isEmailNotifications());
        assertTrue(updated.isWhatsappNotifications());
    }

    @Test
    void customerCanDeactivateOwnAccountWhileAdminIsBlocked() {
        User customer = customer("buyer@example.com", passwordEncoder.encode("secret123"));
        when(userRepository.findByEmail("buyer@example.com")).thenReturn(Optional.of(customer));

        assertThrows(IllegalArgumentException.class, () ->
                profileService.deactivateAccount("buyer@example.com",
                        new DeactivateAccountRequest("wrong", true)));

        profileService.deactivateAccount("buyer@example.com",
                new DeactivateAccountRequest("secret123", true));
        assertEquals(UserStatus.INACTIVE, customer.getStatus());

        User admin = customer("admin@example.com", passwordEncoder.encode("secret123"));
        admin.setRole(Role.ROLE_ADMIN);
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));

        assertThrows(ResponseStatusException.class, () ->
                profileService.deactivateAccount("admin@example.com",
                        new DeactivateAccountRequest("secret123", true)));
        assertThrows(ResponseStatusException.class, () ->
                profileService.updateProfile("admin@example.com",
                        new UpdateProfileRequest("A", "B", "123")));
    }

    private User customer(String email, String hashedPassword) {
        User u = new User();
        u.setId(1L);
        u.setEmail(email);
        u.setPassword(hashedPassword);
        u.setFirstName("Jane");
        u.setLastName("Doe");
        u.setWhatsappNo("+819012345678");
        u.setRole(Role.ROLE_CUSTOMER);
        u.setStatus(UserStatus.ACTIVE);
        return u;
    }
}
