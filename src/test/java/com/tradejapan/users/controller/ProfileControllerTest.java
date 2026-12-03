package com.tradejapan.users.controller;

import com.tradejapan.common.exception.GlobalExceptionHandler;
import com.tradejapan.users.model.Role;
import com.tradejapan.users.model.User;
import com.tradejapan.users.model.UserStatus;
import com.tradejapan.users.repository.UserRepository;
import com.tradejapan.users.service.ProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProfileControllerTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private MockMvc mockMvc;
    private UsernamePasswordAuthenticationToken auth;
    private User user;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        ProfileService profileService = new ProfileService(userRepository, passwordEncoder);
        ProfileController controller = new ProfileController(profileService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        auth = new UsernamePasswordAuthenticationToken("buyer@example.com", null, List.of());

        user = new User();
        user.setId(1L);
        user.setEmail("buyer@example.com");
        user.setFirstName("Jane");
        user.setLastName("Doe");
        user.setWhatsappNo("+819012345678");
        user.setPassword(passwordEncoder.encode("oldpass123"));
        user.setRole(Role.ROLE_CUSTOMER);
        user.setStatus(UserStatus.ACTIVE);
        user.setPreferredCurrency("USD");

        when(userRepository.findByEmail("buyer@example.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void getProfileDoesNotExposePasswordHash() throws Exception {
        mockMvc.perform(get("/api/profile").principal(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("buyer@example.com"))
                .andExpect(jsonPath("$.hasPassword").value(true))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void changePasswordValidatesLengthAndUpdatesHashWhenValid() throws Exception {
        mockMvc.perform(put("/api/profile/password")
                        .principal(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"oldpass123\",\"newPassword\":\"short\",\"confirmPassword\":\"short\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/profile/password")
                        .principal(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"oldpass123\",\"newPassword\":\"newpass123\",\"confirmPassword\":\"newpass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password updated successfully"));

        assertTrue(passwordEncoder.matches("newpass123", user.getPassword()));
    }

    @Test
    void updatePreferencesAndDeactivateUpdateUserState() throws Exception {
        mockMvc.perform(put("/api/profile/preferences")
                        .principal(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"preferredCountry\":\"Kenya\",\"preferredCurrency\":\"JPY\",\"emailNotifications\":true,\"whatsappNotifications\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preferredCountry").value("Kenya"))
                .andExpect(jsonPath("$.preferredCurrency").value("JPY"))
                .andExpect(jsonPath("$.whatsappNotifications").value(false));

        mockMvc.perform(post("/api/profile/deactivate")
                        .principal(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"oldpass123\",\"confirm\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Your account has been deactivated."));

        assertEquals(UserStatus.INACTIVE, user.getStatus());
    }
}
