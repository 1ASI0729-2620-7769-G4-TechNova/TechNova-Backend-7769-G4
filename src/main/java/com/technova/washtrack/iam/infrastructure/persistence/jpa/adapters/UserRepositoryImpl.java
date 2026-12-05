package com.technova.washtrack.iam.infrastructure.persistence.jpa.adapters;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.technova.washtrack.iam.domain.model.aggregates.User;
import com.technova.washtrack.iam.domain.repositories.UserRepository;
import com.technova.washtrack.iam.infrastructure.persistence.jpa.assemblers.UserPersistenceAssembler;
import com.technova.washtrack.iam.infrastructure.persistence.jpa.repositories.UserPersistenceRepository;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final UserPersistenceRepository userPersistenceRepository;

    public UserRepositoryImpl(UserPersistenceRepository userPersistenceRepository) {
        this.userPersistenceRepository = userPersistenceRepository;
    }

    @Override
    public Optional<User> findById(Long id) {
        return userPersistenceRepository.findById(id).map(UserPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userPersistenceRepository.findByUsername(username)
                .map(UserPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public Optional<User> findByAssignmentId(Long assignmentId) {
        return userPersistenceRepository.findByAssignmentsId(assignmentId)
                .map(UserPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<User> findAll() {
        return userPersistenceRepository.findAll().stream().map(UserPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public User save(User user) {
        var saved = userPersistenceRepository.save(UserPersistenceAssembler.toPersistenceFromDomain(user));
        return UserPersistenceAssembler.toDomainFromPersistence(saved);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userPersistenceRepository.existsByUsername(username);
    }

    @Override
    public void deleteById(Long id) {
        userPersistenceRepository.deleteById(id);
    }
}
