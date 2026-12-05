package com.technova.washtrack.iam.interfaces.rest.resources;

import java.time.Instant;

public record RoleAssignmentResource(Long id, Long userId, Long roleId, Instant assignedAt, String status) {
}
