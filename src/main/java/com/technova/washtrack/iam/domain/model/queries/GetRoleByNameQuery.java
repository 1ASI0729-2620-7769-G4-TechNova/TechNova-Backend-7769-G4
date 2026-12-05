package com.technova.washtrack.iam.domain.model.queries;

import com.technova.washtrack.iam.domain.model.valueobjects.Roles;

public record GetRoleByNameQuery(Roles name) {
}
