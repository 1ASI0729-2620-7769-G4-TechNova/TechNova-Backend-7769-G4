package com.technova.washtrack.iam.interfaces.rest;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.technova.washtrack.iam.application.commandservices.UserCommandService;
import com.technova.washtrack.iam.application.queryservices.UserQueryService;
import com.technova.washtrack.iam.domain.model.commands.AssignRoleCommand;
import com.technova.washtrack.iam.domain.model.commands.RevokeRoleCommand;
import com.technova.washtrack.iam.domain.model.queries.GetAllUsersQuery;
import com.technova.washtrack.iam.domain.model.valueobjects.RoleAssignmentStatus;
import com.technova.washtrack.iam.interfaces.rest.resources.CreateRoleAssignmentResource;
import com.technova.washtrack.iam.interfaces.rest.resources.RoleAssignmentResource;
import com.technova.washtrack.iam.interfaces.rest.resources.UpdateRoleAssignmentResource;
import com.technova.washtrack.iam.interfaces.rest.transform.RoleAssignmentResourceFromEntityAssembler;
import com.technova.washtrack.shared.application.result.ApplicationError;
import com.technova.washtrack.shared.interfaces.rest.transform.ResponseEntityAssembler;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/v1/roleAssignments", produces = "application/json")
@Tag(name = "Role assignments", description = "Roles granted to users, with their history")
public class RoleAssignmentsController {

    private final UserQueryService userQueryService;
    private final UserCommandService userCommandService;

    public RoleAssignmentsController(UserQueryService userQueryService, UserCommandService userCommandService) {
        this.userQueryService = userQueryService;
        this.userCommandService = userCommandService;
    }

    @GetMapping
    @Operation(summary = "Get every role assignment, revoked ones included")
    public ResponseEntity<List<RoleAssignmentResource>> getAllRoleAssignments() {
        var assignments = userQueryService.handle(new GetAllUsersQuery()).stream()
                .flatMap(user -> RoleAssignmentResourceFromEntityAssembler.toResourcesFromEntity(user).stream())
                .toList();
        return ResponseEntity.ok(assignments);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign a role to a user (ADMIN)")
    public ResponseEntity<?> assignRole(@Valid @RequestBody CreateRoleAssignmentResource resource) {
        var result = userCommandService.handle(new AssignRoleCommand(resource.userId(), resource.roleId()));
        return ResponseEntityAssembler.toResponseEntityFromResult(result,
                user -> user.getAssignments().stream()
                        .filter(a -> a.isActive() && a.getRole().getId().equals(resource.roleId()))
                        .map(a -> RoleAssignmentResourceFromEntityAssembler.toResourceFromEntity(user.getId(), a))
                        .findFirst().orElseThrow(),
                HttpStatus.CREATED);
    }

    @PatchMapping("/{assignmentId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Revoke a role assignment (ADMIN); only status REVOKE is accepted")
    public ResponseEntity<?> revokeRole(@PathVariable Long assignmentId,
            @Valid @RequestBody UpdateRoleAssignmentResource resource) {
        if (resource.status() != RoleAssignmentStatus.REVOKE) {
            return ResponseEntityAssembler.toResponseFromApplicationError(
                    ApplicationError.validationError("status", "Only REVOKE can be set"));
        }
        var result = userCommandService.handle(new RevokeRoleCommand(assignmentId));
        return ResponseEntityAssembler.toResponseEntityFromResult(result,
                user -> RoleAssignmentResourceFromEntityAssembler.toResourceFromEntity(user.getId(),
                        user.findAssignment(assignmentId).orElseThrow()),
                HttpStatus.OK);
    }
}
