package com.technova.washtrack.iam.interfaces.rest.transform;

import com.technova.washtrack.iam.domain.model.entities.Role;
import com.technova.washtrack.iam.interfaces.rest.resources.RoleResource;

public final class RoleResourceFromEntityAssembler {

    private RoleResourceFromEntityAssembler() {
    }

    public static RoleResource toResourceFromEntity(Role role) {
        return new RoleResource(role.getId(), role.getStringName());
    }
}
