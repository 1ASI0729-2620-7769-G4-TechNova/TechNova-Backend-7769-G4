package com.technova.washtrack.iam.interfaces.rest;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.technova.washtrack.iam.application.queryservices.RoleQueryService;
import com.technova.washtrack.iam.domain.model.queries.GetAllRolesQuery;
import com.technova.washtrack.iam.interfaces.rest.resources.RoleResource;
import com.technova.washtrack.iam.interfaces.rest.transform.RoleResourceFromEntityAssembler;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(value = "/api/v1/roles", produces = "application/json")
@Tag(name = "Roles", description = "Roles a user can hold")
public class RolesController {

    private final RoleQueryService roleQueryService;

    public RolesController(RoleQueryService roleQueryService) {
        this.roleQueryService = roleQueryService;
    }

    @GetMapping
    @Operation(summary = "Get all roles")
    public ResponseEntity<List<RoleResource>> getAllRoles() {
        var roles = roleQueryService.handle(new GetAllRolesQuery()).stream()
                .map(RoleResourceFromEntityAssembler::toResourceFromEntity).toList();
        return ResponseEntity.ok(roles);
    }
}
