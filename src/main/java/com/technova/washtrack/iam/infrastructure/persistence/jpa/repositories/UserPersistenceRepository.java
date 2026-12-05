package com.technova.washtrack.iam.infrastructure.persistence.jpa.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.technova.washtrack.iam.infrastructure.persistence.jpa.entities.UserPersistenceEntity;

@Repository
public interface UserPersistenceRepository extends JpaRepository<UserPersistenceEntity, Long> {
    Optional<UserPersistenceEntity> findByUsername(String username);
    Optional<UserPersistenceEntity> findByAssignmentsId(Long assignmentId);
    boolean existsByUsername(String username);
}
