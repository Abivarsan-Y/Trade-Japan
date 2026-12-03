package com.tradejapan.users.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Payload for updating a user's basic profile contact details. */
public record UpdateProfileRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must be 100 characters or less")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name must be 100 characters or less")
        String lastName,

        @NotBlank(message = "WhatsApp number is required")
        @Size(max = 40, message = "WhatsApp number must be 40 characters or less")
        String whatsappNo
) {}
