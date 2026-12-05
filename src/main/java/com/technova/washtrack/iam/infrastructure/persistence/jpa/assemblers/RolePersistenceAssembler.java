package com.technova.washtrack.iam.infrastructure.persistence.jpa.assemblers;

import com.technova.washtrack.iam.domain.model.entities.Role;
import com.technova.washtrack.iam.infrastructure.persistence.jpa.entities.RolePersistenceEntity;

public final class RolePersistenceAssembler {

    private RolePersistenceAssembler() {
    }

    public static Role toDomainFromPersistence(RolePersistenceEntity entity) {
        return new Role(entity.getId(), entity.getName());
    }

    public static RolePersistenceEntity toPersistenceFromDomain(Role role) {
        var entity = new RolePersistenceEntity();
        entity.setId(role.getId());
        entity.setName(role.getName());
        return entity;
    }
}
