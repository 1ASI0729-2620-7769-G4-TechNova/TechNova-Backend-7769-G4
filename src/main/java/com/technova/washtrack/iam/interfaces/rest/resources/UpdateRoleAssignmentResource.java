package com.technova.washtrack.iam.interfaces.rest.resources;

import com.technova.washtrack.iam.domain.model.valueobjects.RoleAssignmentStatus;

import jakarta.validation.constraints.NotNull;

/** Only the REVOKE status can be set. */
public record UpdateRoleAssignmentResource(@NotNull RoleAssignmentStatus status) {
}
