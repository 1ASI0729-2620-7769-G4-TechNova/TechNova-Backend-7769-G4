package com.technova.washtrack.iam.application.commandservices;

import com.technova.washtrack.iam.domain.model.commands.SeedRolesCommand;

public interface RoleCommandService {
    void handle(SeedRolesCommand command);
}
