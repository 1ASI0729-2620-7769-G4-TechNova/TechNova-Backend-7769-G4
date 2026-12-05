package com.technova.washtrack.iam.domain.model.valueobjects;

/** Lifecycle status of a user account; only ACTIVE accounts can sign in. */
public enum UserStatus {
    ACTIVE,
    INACTIVE,
    BLOCKED
}
