package com.technova.washtrack.iam.domain.model.entities;

import java.time.Instant;

import com.technova.washtrack.iam.domain.model.valueobjects.RoleAssignmentStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** The assignment of a role to a user, kept after it is revoked so the history remains. */
@Getter
@AllArgsConstructor
public class RoleAssignment {

    private Long id;
    private Role role;
    private Instant assignedAt;
    private RoleAssignmentStatus status;

    public RoleAssignment(Role role) {
        this(null, role, Instant.now(), RoleAssignmentStatus.ASSIGNED);
    }

    public boolean isActive() {
        return status == RoleAssignmentStatus.ASSIGNED;
    }

    public void revoke() {
        this.status = RoleAssignmentStatus.REVOKE;
    }
}
