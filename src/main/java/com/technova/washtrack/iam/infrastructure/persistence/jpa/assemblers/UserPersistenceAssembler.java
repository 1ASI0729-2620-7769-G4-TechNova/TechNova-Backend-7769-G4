package com.technova.washtrack.iam.infrastructure.persistence.jpa.assemblers;

import com.technova.washtrack.iam.domain.model.aggregates.User;
import com.technova.washtrack.iam.domain.model.entities.RoleAssignment;
import com.technova.washtrack.iam.infrastructure.persistence.jpa.entities.RoleAssignmentPersistenceEntity;
import com.technova.washtrack.iam.infrastructure.persistence.jpa.entities.UserPersistenceEntity;

public final class UserPersistenceAssembler {

    private UserPersistenceAssembler() {
    }

    public static User toDomainFromPersistence(UserPersistenceEntity entity) {
        var assignments = entity.getAssignments().stream()
                .map(a -> new RoleAssignment(a.getId(), RolePersistenceAssembler.toDomainFromPersistence(a.getRole()),
                        a.getAssignedAt(), a.getStatus()))
                .toList();
        return User.reconstitute(entity.getId(), entity.getUsername(), entity.getPassword(), entity.getFirstName(),
                entity.getLastName(), entity.getAccountType(), entity.getBusinessName(), entity.getStatus(),
                assignments);
    }

    /** New users and assignments keep a null id so JPA generates it. */
    public static UserPersistenceEntity toPersistenceFromDomain(User user) {
        var entity = new UserPersistenceEntity();
        entity.setId(user.getId());
        entity.setUsername(user.getUsername());
        entity.setPassword(user.getPassword());
        entity.setFirstName(user.getFirstName());
        entity.setLastName(user.getLastName());
        entity.setAccountType(user.getAccountType());
        entity.setBusinessName(user.getBusinessName());
        entity.setStatus(user.getStatus());
        user.getAssignments().forEach(assignment -> {
            var assignmentEntity = new RoleAssignmentPersistenceEntity();
            assignmentEntity.setId(assignment.getId());
            assignmentEntity.setRole(RolePersistenceAssembler.toPersistenceFromDomain(assignment.getRole()));
            assignmentEntity.setAssignedAt(assignment.getAssignedAt());
            assignmentEntity.setStatus(assignment.getStatus());
            entity.getAssignments().add(assignmentEntity);
        });
        return entity;
    }
}
