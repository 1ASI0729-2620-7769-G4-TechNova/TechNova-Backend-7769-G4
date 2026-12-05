package com.technova.washtrack.iam.interfaces.rest.transform;

import java.util.List;

import com.technova.washtrack.iam.domain.model.commands.SignUpCommand;
import com.technova.washtrack.iam.interfaces.rest.resources.SignUpResource;

public final class SignUpCommandFromResourceAssembler {

    private SignUpCommandFromResourceAssembler() {
    }

    public static SignUpCommand toCommandFromResource(SignUpResource resource) {
        return new SignUpCommand(resource.username(), resource.password(), resource.firstName(), resource.lastName(),
                resource.accountType(), resource.businessName(), List.of());
    }
}
