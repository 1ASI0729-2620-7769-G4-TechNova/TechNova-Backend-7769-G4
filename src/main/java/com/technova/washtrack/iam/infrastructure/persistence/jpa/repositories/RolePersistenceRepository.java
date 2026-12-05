package com.technova.washtrack.iam.infrastructure.persistence.jpa.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.technova.washtrack.iam.domain.model.valueobjects.Roles;
import com.technova.washtrack.iam.infrastructure.persistence.jpa.entities.RolePersistenceEntity;

@Repository
public interface RolePersistenceRepository extends JpaRepository<RolePersistenceEntity, Long> {
    Optional<RolePersistenceEntity> findByName(Roles name);
    boolean existsByName(Roles name);
}
