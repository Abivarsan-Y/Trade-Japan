package com.tradejapan.users.service;

import com.tradejapan.common.exception.ResourceNotFoundException;
import com.tradejapan.users.dto.ChangePasswordRequest;
import com.tradejapan.users.dto.DeactivateAccountRequest;
import com.tradejapan.users.dto.UpdatePreferencesRequest;
import com.tradejapan.users.dto.UpdateProfileRequest;
import com.tradejapan.users.model.Role;
import com.tradejapan.users.model.User;
import com.tradejapan.users.model.UserStatus;
import com.tradejapan.users.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Set;

/** Handles user profile details, password changes, preferences, and self-service deactivation. */
@Service
public class ProfileService {

    private static final Set<String> SUPPORTED_CURRENCIES =
            Set.of("USD", "JPY", "EUR", "GBP", "AUD", "CAD", "LKR");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfileService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Password hash is never sent: User.password is WRITE_ONLY in JSON
    public User getProfile(String email) {
        return findOrThrow(email);
    }

    public User updateProfile(String email, UpdateProfileRequest request) {
        User user = findOrThrow(email);
        // An Admin cannot edit the profile here: the Super Admin changes admin details in Admin panel > Admins
        if (user.getRole() == Role.ROLE_ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Admin profiles are managed by the Super Admin (Admin panel > Admins).");
        }
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setWhatsappNo(request.whatsappNo().trim());
        return userRepository.save(user);
    }

    public void changePassword(String email, ChangePasswordRequest request) {
        User user = findOrThrow(email);

        String newPassword = request.newPassword();
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("New password must be at least 8 characters");
        }
        if (request.confirmPassword() != null && !newPassword.equals(request.confirmPassword())) {
            throw new IllegalArgumentException("New passwords do not match");
        }

        if (user.isHasPassword()) {
            if (request.currentPassword() == null
                    || !passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
                throw new IllegalArgumentException("Current password is incorrect");
            }
            if (passwordEncoder.matches(newPassword, user.getPassword())) {
                throw new IllegalArgumentException("New password must be different from your current password");
            }
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public User updatePreferences(String email, UpdatePreferencesRequest request) {
        User user = findOrThrow(email);

        if (request.preferredCountry() != null) {
            String country = request.preferredCountry().trim();
            user.setPreferredCountry(country.isEmpty() ? null : country);
        }
        if (request.preferredCurrency() != null && !request.preferredCurrency().isBlank()) {
            String currency = request.preferredCurrency().trim().toUpperCase(Locale.ROOT);
            if (!SUPPORTED_CURRENCIES.contains(currency)) {
                throw new IllegalArgumentException("Unsupported currency: " + currency);
            }
            user.setPreferredCurrency(currency);
        }
        if (request.emailNotifications() != null) {
            user.setEmailNotifications(request.emailNotifications());
        }
        if (request.whatsappNotifications() != null) {
            user.setWhatsappNotifications(request.whatsappNotifications());
        }

        return userRepository.save(user);
    }

    public void deactivateAccount(String email, DeactivateAccountRequest request) {
        User user = findOrThrow(email);
        if (user.getRole() != Role.ROLE_CUSTOMER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Staff accounts can only be deactivated by a Super Admin.");
        }
        if (request == null || !request.confirm()) {
            throw new IllegalArgumentException("Please confirm that you want to deactivate your account");
        }
        if (user.isHasPassword()) {
            if (request.currentPassword() == null
                    || !passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
                throw new IllegalArgumentException("Current password is incorrect");
            }
        }
        user.setStatus(UserStatus.INACTIVE);
        userRepository.save(user);
    }

    private User findOrThrow(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
