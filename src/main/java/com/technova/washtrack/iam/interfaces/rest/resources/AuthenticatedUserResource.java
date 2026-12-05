package com.technova.washtrack.iam.interfaces.rest.resources;

public record AuthenticatedUserResource(Long id, String username, String token) {
}
