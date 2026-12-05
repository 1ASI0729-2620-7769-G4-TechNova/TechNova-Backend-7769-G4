package com.technova.washtrack.iam.application.internal.eventhandlers;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.technova.washtrack.iam.application.commandservices.RoleCommandService;
import com.technova.washtrack.iam.application.commandservices.UserCommandService;
import com.technova.washtrack.iam.application.queryservices.UserQueryService;
import com.technova.washtrack.iam.domain.model.commands.SeedRolesCommand;
import com.technova.washtrack.iam.domain.model.commands.SignUpCommand;
import com.technova.washtrack.iam.domain.model.entities.Role;
import com.technova.washtrack.iam.domain.model.queries.GetUserByUsernameQuery;
import com.technova.washtrack.iam.domain.model.valueobjects.AccountType;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Seeds the roles and the demo accounts ({@code seed/iam-users.json}) once the application is ready.
 * Existing users are left untouched, so a restart never resets a password.
 */
@Service
@Slf4j
public class ApplicationReadyEventHandler {

    private final RoleCommandService roleCommandService;
    private final UserCommandService userCommandService;
    private final UserQueryService userQueryService;

    public ApplicationReadyEventHandler(RoleCommandService roleCommandService, UserCommandService userCommandService,
            UserQueryService userQueryService) {
        this.roleCommandService = roleCommandService;
        this.userCommandService = userCommandService;
        this.userQueryService = userQueryService;
    }

    @EventListener
    public void on(ApplicationReadyEvent event) throws IOException {
        log.info("Verifying if roles seeding is needed for {}", event.getApplicationContext().getId());
        roleCommandService.handle(new SeedRolesCommand());
        seedDemoUsers();
        log.info("IAM seeding verification finished");
    }

    private void seedDemoUsers() throws IOException {
        List<SeedUser> users;
        try (InputStream in = new ClassPathResource("seed/iam-users.json").getInputStream()) {
            users = JsonMapper.builder().build().readValue(in, new TypeReference<>() {
            });
        }
        users.stream()
                .filter(user -> userQueryService.handle(new GetUserByUsernameQuery(user.username())).isEmpty())
                .forEach(user -> userCommandService.handle(new SignUpCommand(user.username(), user.password(),
                        user.firstName(), user.lastName(), user.accountType(), user.businessName(),
                        user.roles().stream().map(Role::toRoleFromName).toList())));
    }

    record SeedUser(String username, String password, String firstName, String lastName,
            AccountType accountType, String businessName, List<String> roles) {
    }
}
