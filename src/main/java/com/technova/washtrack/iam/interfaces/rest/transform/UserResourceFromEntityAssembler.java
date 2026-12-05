package com.technova.washtrack.iam.interfaces.rest.transform;

import com.technova.washtrack.iam.domain.model.aggregates.User;
import com.technova.washtrack.iam.domain.model.entities.Role;
import com.technova.washtrack.iam.interfaces.rest.resources.UserResource;

public final class UserResourceFromEntityAssembler {

    private UserResourceFromEntityAssembler() {
    }

    public static UserResource toResourceFromEntity(User user) {
        var roles = user.getRoles().stream().map(Role::getStringName).sorted().toList();
        return new UserResource(user.getId(), user.getUsername(), user.getFirstName(), user.getLastName(),
                user.getAccountType().name(), user.getBusinessName(), user.getStatus().name(), roles);
    }
}
