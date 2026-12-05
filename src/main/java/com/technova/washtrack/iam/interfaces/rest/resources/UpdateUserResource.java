package com.technova.washtrack.iam.interfaces.rest.resources;

import com.technova.washtrack.iam.domain.model.valueobjects.UserStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateUserResource(@NotBlank String username, @NotBlank String firstName, @NotNull String lastName,
        @NotNull UserStatus status) {
}
