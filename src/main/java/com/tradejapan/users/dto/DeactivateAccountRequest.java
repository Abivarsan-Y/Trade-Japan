package com.tradejapan.users.dto;

/** Payload for self-service customer account deactivation. */
public record DeactivateAccountRequest(
        String currentPassword,
        boolean confirm
) {}
