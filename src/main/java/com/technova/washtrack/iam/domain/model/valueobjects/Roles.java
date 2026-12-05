package com.technova.washtrack.iam.domain.model.valueobjects;

/** Roles a user can hold; the names are the Spring Security authorities. */
public enum Roles {
    ROLE_USER,
    ROLE_ADMIN,
    ROLE_OPERATOR,
    ROLE_DRIVER
}
