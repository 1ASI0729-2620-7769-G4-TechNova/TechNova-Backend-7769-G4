package com.technova.washtrack.iam.domain.repositories;

import java.util.List;
import java.util.Optional;

import com.technova.washtrack.iam.domain.model.aggregates.User;

public interface UserRepository {
    Optional<User> findById(Long id);
    Optional<User> findByUsername(String username);
    Optional<User> findByAssignmentId(Long assignmentId);
    List<User> findAll();
    User save(User user);
    boolean existsByUsername(String username);
    void deleteById(Long id);
}
