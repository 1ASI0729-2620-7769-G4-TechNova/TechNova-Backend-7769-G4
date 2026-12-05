package com.technova.washtrack.iam.interfaces.rest.resources;

import java.util.List;

public record UserResource(Long id, String username, String firstName, String lastName, String accountType,
        String businessName, String status, List<String> roles) {
}
