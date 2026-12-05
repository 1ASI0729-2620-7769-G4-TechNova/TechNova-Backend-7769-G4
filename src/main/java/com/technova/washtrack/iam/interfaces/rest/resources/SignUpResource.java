package com.technova.washtrack.iam.interfaces.rest.resources;

import com.technova.washtrack.iam.domain.model.valueobjects.AccountType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Public sign-up: the account gets the default role; other roles are granted by an administrator. */
public record SignUpResource(@NotBlank String username, @NotBlank String password, @NotBlank String firstName,
        @NotNull String lastName, AccountType accountType, String businessName) {
}
