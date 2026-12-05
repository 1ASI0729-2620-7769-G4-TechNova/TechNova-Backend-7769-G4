package com.technova.washtrack.iam.domain.repositories;

import java.util.List;
import java.util.Optional;

import com.technova.washtrack.iam.domain.model.entities.Role;
import com.technova.washtrack.iam.domain.model.valueobjects.Roles;

public interface RoleRepository {
    Optional<Role> findById(Long id);
    Optional<Role> findByName(Roles name);
    List<Role> findAll();
    Role save(Role role);
    boolean existsByName(Roles name);
}
