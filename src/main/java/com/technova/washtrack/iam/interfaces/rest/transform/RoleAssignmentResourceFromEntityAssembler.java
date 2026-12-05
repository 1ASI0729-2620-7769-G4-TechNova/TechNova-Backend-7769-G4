package com.technova.washtrack.iam.interfaces.rest.transform;

import java.util.List;

import com.technova.washtrack.iam.domain.model.aggregates.User;
import com.technova.washtrack.iam.domain.model.entities.RoleAssignment;
import com.technova.washtrack.iam.interfaces.rest.resources.RoleAssignmentResource;

public final class RoleAssignmentResourceFromEntityAssembler {

    private RoleAssignmentResourceFromEntityAssembler() {
    }

    public static RoleAssignmentResource toResourceFromEntity(Long userId, RoleAssignment assignment) {
        return new RoleAssignmentResource(assignment.getId(), userId, assignment.getRole().getId(),
                assignment.getAssignedAt(), assignment.getStatus().name());
    }

    /** Every assignment of a user, revoked ones included. */
    public static List<RoleAssignmentResource> toResourcesFromEntity(User user) {
        return user.getAssignments().stream().map(a -> toResourceFromEntity(user.getId(), a)).toList();
    }
}
