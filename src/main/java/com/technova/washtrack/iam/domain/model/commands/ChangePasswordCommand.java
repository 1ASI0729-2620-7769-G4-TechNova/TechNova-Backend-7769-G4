package com.technova.washtrack.iam.domain.model.commands;

/** Changes the password of a user; only that same user (the requester) may do it. */
public record ChangePasswordCommand(Long userId, String requesterUsername, String currentPassword, String newPassword) {
}
