package com.technova.washtrack.iam.application.queryservices;

import java.util.List;
import java.util.Optional;

import com.technova.washtrack.iam.domain.model.aggregates.User;
import com.technova.washtrack.iam.domain.model.queries.GetAllUsersQuery;
import com.technova.washtrack.iam.domain.model.queries.GetUserByIdQuery;
import com.technova.washtrack.iam.domain.model.queries.GetUserByUsernameQuery;

public interface UserQueryService {
    List<User> handle(GetAllUsersQuery query);
    Optional<User> handle(GetUserByIdQuery query);
    Optional<User> handle(GetUserByUsernameQuery query);
}
