package com.technova.washtrack.iam.infrastructure.persistence.jpa.adapters;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.technova.washtrack.iam.domain.model.entities.Role;
import com.technova.washtrack.iam.domain.model.valueobjects.Roles;
import com.technova.washtrack.iam.domain.repositories.RoleRepository;
import com.technova.washtrack.iam.infrastructure.persistence.jpa.assemblers.RolePersistenceAssembler;
import com.technova.washtrack.iam.infrastructure.persistence.jpa.repositories.RolePersistenceRepository;

@Repository
public class RoleRepositoryImpl implements RoleRepository {

    private final RolePersistenceRepository rolePersistenceRepository;

    public RoleRepositoryImpl(RolePersistenceRepository rolePersistenceRepository) {
        this.rolePersistenceRepository = rolePersistenceRepository;
    }

    @Override
    public Optional<Role> findById(Long id) {
        return rolePersistenceRepository.findById(id).map(RolePersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public Optional<Role> findByName(Roles name) {
        return rolePersistenceRepository.findByName(name).map(RolePersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<Role> findAll() {
        return rolePersistenceRepository.findAll().stream().map(RolePersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public Role save(Role role) {
        var saved = rolePersistenceRepository.save(RolePersistenceAssembler.toPersistenceFromDomain(role));
        return RolePersistenceAssembler.toDomainFromPersistence(saved);
    }

    @Override
    public boolean existsByName(Roles name) {
        return rolePersistenceRepository.existsByName(name);
    }
}
