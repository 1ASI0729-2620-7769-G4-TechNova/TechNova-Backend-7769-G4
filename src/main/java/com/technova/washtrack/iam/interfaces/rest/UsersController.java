package com.technova.washtrack.iam.interfaces.rest;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.technova.washtrack.iam.application.commandservices.UserCommandService;
import com.technova.washtrack.iam.application.queryservices.UserQueryService;
import com.technova.washtrack.iam.domain.model.commands.ChangePasswordCommand;
import com.technova.washtrack.iam.domain.model.commands.DeleteUserCommand;
import com.technova.washtrack.iam.domain.model.commands.UpdateUserCommand;
import com.technova.washtrack.iam.domain.model.queries.GetAllUsersQuery;
import com.technova.washtrack.iam.domain.model.queries.GetUserByIdQuery;
import com.technova.washtrack.iam.interfaces.rest.resources.ChangePasswordResource;
import com.technova.washtrack.iam.interfaces.rest.resources.SignUpResource;
import com.technova.washtrack.iam.interfaces.rest.resources.UpdateUserResource;
import com.technova.washtrack.iam.interfaces.rest.resources.UserResource;
import com.technova.washtrack.iam.interfaces.rest.transform.SignUpCommandFromResourceAssembler;
import com.technova.washtrack.iam.interfaces.rest.transform.UserResourceFromEntityAssembler;
import com.technova.washtrack.shared.interfaces.rest.transform.ResponseEntityAssembler;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/v1/users", produces = "application/json")
@Tag(name = "Users", description = "Sign-up and administration of user accounts")
public class UsersController {

    private final UserQueryService userQueryService;
    private final UserCommandService userCommandService;

    public UsersController(UserQueryService userQueryService, UserCommandService userCommandService) {
        this.userQueryService = userQueryService;
        this.userCommandService = userCommandService;
    }

    @GetMapping
    @Operation(summary = "Get all users")
    public ResponseEntity<List<UserResource>> getAllUsers() {
        var users = userQueryService.handle(new GetAllUsersQuery()).stream()
                .map(UserResourceFromEntityAssembler::toResourceFromEntity).toList();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user by id")
    public ResponseEntity<UserResource> getUserById(@PathVariable Long userId) {
        return userQueryService.handle(new GetUserByIdQuery(userId))
                .map(user -> ResponseEntity.ok(UserResourceFromEntityAssembler.toResourceFromEntity(user)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Sign up (create a user)", description = "Public; 409 when the username is taken")
    public ResponseEntity<?> createUser(@Valid @RequestBody SignUpResource signUpResource) {
        var result = userCommandService.handle(SignUpCommandFromResourceAssembler.toCommandFromResource(signUpResource));
        return ResponseEntityAssembler.toResponseEntityFromResult(result,
                UserResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.CREATED);
    }

    @PatchMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update the data and status of a user (ADMIN)")
    public ResponseEntity<?> updateUser(@PathVariable Long userId, @Valid @RequestBody UpdateUserResource resource) {
        var result = userCommandService.handle(new UpdateUserCommand(userId, resource.username(),
                resource.firstName(), resource.lastName(), resource.status()));
        return ResponseEntityAssembler.toResponseEntityFromResult(result,
                UserResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.OK);
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a user (ADMIN)")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId) {
        var result = userCommandService.handle(new DeleteUserCommand(userId));
        return ResponseEntityAssembler.toResponseEntityFromResult(result, id -> null, HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{userId}/password")
    @Operation(summary = "Change the password of the signed-in user",
            description = "400 when the current password is wrong or equals the new one, 403 for another user")
    public ResponseEntity<?> changePassword(@PathVariable Long userId,
            @Valid @RequestBody ChangePasswordResource resource, Authentication authentication) {
        var result = userCommandService.handle(new ChangePasswordCommand(userId, authentication.getName(),
                resource.currentPassword(), resource.newPassword()));
        return ResponseEntityAssembler.toResponseEntityFromResult(result, user -> null, HttpStatus.NO_CONTENT);
    }
}
