package com.technova.washtrack.iam.interfaces.rest.transform;

import com.technova.washtrack.iam.domain.model.commands.SignInCommand;
import com.technova.washtrack.iam.interfaces.rest.resources.SignInResource;

public final class SignInCommandFromResourceAssembler {

    private SignInCommandFromResourceAssembler() {
    }

    public static SignInCommand toCommandFromResource(SignInResource resource) {
        return new SignInCommand(resource.username(), resource.password());
    }
}
