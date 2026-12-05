package com.technova.washtrack.iam.application.internal.queryservices;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.technova.washtrack.iam.application.queryservices.UserQueryService;
import com.technova.washtrack.iam.domain.model.aggregates.User;
import com.technova.washtrack.iam.domain.model.queries.GetAllUsersQuery;
import com.technova.washtrack.iam.domain.model.queries.GetUserByIdQuery;
import com.technova.washtrack.iam.domain.model.queries.GetUserByUsernameQuery;
import com.technova.washtrack.iam.domain.repositories.UserRepository;

@Service
public class UserQueryServiceImpl implements UserQueryService {

    private final UserRepository userRepository;

    public UserQueryServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> handle(GetAllUsersQuery query) {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> handle(GetUserByIdQuery query) {
        return userRepository.findById(query.userId());
    }

    @Override
    public Optional<User> handle(GetUserByUsernameQuery query) {
        return userRepository.findByUsername(query.username());
    }
}
