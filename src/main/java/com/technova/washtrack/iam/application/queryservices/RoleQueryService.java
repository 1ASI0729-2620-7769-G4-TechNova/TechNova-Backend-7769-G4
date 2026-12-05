package com.technova.washtrack.iam.application.queryservices;

import java.util.List;
import java.util.Optional;

import com.technova.washtrack.iam.domain.model.entities.Role;
import com.technova.washtrack.iam.domain.model.queries.GetAllRolesQuery;
import com.technova.washtrack.iam.domain.model.queries.GetRoleByNameQuery;

public interface RoleQueryService {
    List<Role> handle(GetAllRolesQuery query);
    Optional<Role> handle(GetRoleByNameQuery query);
}
