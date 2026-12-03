package com.tradejapan.users.dto;

import jakarta.validation.constraints.Size;

/** Payload for updating account shipping and notification preferences. */
public record UpdatePreferencesRequest(
        @Size(max = 100, message = "Preferred country must be 100 characters or less")
        String preferredCountry,

        @Size(max = 10, message = "Currency code is invalid")
        String preferredCurrency,

        Boolean emailNotifications,
        Boolean whatsappNotifications
) {}
