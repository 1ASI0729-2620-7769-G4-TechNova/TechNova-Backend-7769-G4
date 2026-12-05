package com.technova.washtrack.iam.domain.model.commands;

import com.technova.washtrack.iam.domain.model.valueobjects.UserStatus;

public record UpdateUserCommand(Long userId, String username, String firstName, String lastName, UserStatus status) {
}
