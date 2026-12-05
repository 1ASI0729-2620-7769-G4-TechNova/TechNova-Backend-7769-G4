package com.technova.washtrack.iam.domain.model.commands;

import java.util.List;

import com.technova.washtrack.iam.domain.model.entities.Role;
import com.technova.washtrack.iam.domain.model.valueobjects.AccountType;

public record SignUpCommand(String username, String password, String firstName, String lastName,
        AccountType accountType, String businessName, List<Role> roles) {
}
