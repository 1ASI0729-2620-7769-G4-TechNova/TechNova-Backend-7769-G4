package com.technova.washtrack.iam.interfaces.rest.resources;

import jakarta.validation.constraints.NotNull;

public record CreateRoleAssignmentResource(@NotNull Long userId, @NotNull Long roleId) {
}
