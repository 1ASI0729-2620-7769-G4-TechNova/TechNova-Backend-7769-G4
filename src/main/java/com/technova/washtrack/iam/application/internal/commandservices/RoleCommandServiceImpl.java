package com.technova.washtrack.iam.application.internal.commandservices;

import java.util.Arrays;

import org.springframework.stereotype.Service;

import com.technova.washtrack.iam.application.commandservices.RoleCommandService;
import com.technova.washtrack.iam.domain.model.commands.SeedRolesCommand;
import com.technova.washtrack.iam.domain.model.entities.Role;
import com.technova.washtrack.iam.domain.model.valueobjects.Roles;
import com.technova.washtrack.iam.domain.repositories.RoleRepository;

@Service
public class RoleCommandServiceImpl implements RoleCommandService {

    private final RoleRepository roleRepository;

    public RoleCommandServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void handle(SeedRolesCommand command) {
        Arrays.stream(Roles.values()).forEach(role -> {
            if (!roleRepository.existsByName(role)) {
                roleRepository.save(new Role(role));
            }
        });
    }
}
