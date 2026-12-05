package com.technova.washtrack.iam.interfaces.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.technova.washtrack.iam.application.commandservices.UserCommandService;
import com.technova.washtrack.iam.interfaces.rest.resources.SignInResource;
import com.technova.washtrack.iam.interfaces.rest.transform.AuthenticatedUserResourceFromEntityAssembler;
import com.technova.washtrack.iam.interfaces.rest.transform.SignInCommandFromResourceAssembler;
import com.technova.washtrack.shared.interfaces.rest.transform.ResponseEntityAssembler;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/v1/tokens", produces = "application/json")
@Tag(name = "Tokens", description = "Sign-in: exchanges credentials for a JSON Web Token")
public class TokensController {

    private final UserCommandService userCommandService;

    public TokensController(UserCommandService userCommandService) {
        this.userCommandService = userCommandService;
    }

    @PostMapping
    @Operation(summary = "Generate token",
            description = "Returns the user id, username and a bearer token; 404 unknown user, 400 wrong password, 422 disabled account")
    public ResponseEntity<?> generateToken(@Valid @RequestBody SignInResource signInResource) {
        var result = userCommandService.handle(SignInCommandFromResourceAssembler.toCommandFromResource(signInResource));
        return ResponseEntityAssembler.toResponseEntityFromResult(result,
                auth -> AuthenticatedUserResourceFromEntityAssembler.toResourceFromEntity(auth.getLeft(), auth.getRight()),
                HttpStatus.OK);
    }
}
