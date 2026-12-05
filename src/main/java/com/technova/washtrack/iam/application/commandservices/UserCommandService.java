package com.technova.washtrack.iam.application.commandservices;

import org.apache.commons.lang3.tuple.ImmutablePair;

import com.technova.washtrack.iam.domain.model.aggregates.User;
import com.technova.washtrack.iam.domain.model.commands.AssignRoleCommand;
import com.technova.washtrack.iam.domain.model.commands.ChangePasswordCommand;
import com.technova.washtrack.iam.domain.model.commands.DeleteUserCommand;
import com.technova.washtrack.iam.domain.model.commands.RevokeRoleCommand;
import com.technova.washtrack.iam.domain.model.commands.SignInCommand;
import com.technova.washtrack.iam.domain.model.commands.SignUpCommand;
import com.technova.washtrack.iam.domain.model.commands.UpdateUserCommand;
import com.technova.washtrack.shared.application.result.ApplicationError;
import com.technova.washtrack.shared.application.result.Result;

public interface UserCommandService {
    Result<ImmutablePair<User, String>, ApplicationError> handle(SignInCommand command);
    Result<User, ApplicationError> handle(SignUpCommand command);
    Result<User, ApplicationError> handle(UpdateUserCommand command);
    Result<Long, ApplicationError> handle(DeleteUserCommand command);
    Result<User, ApplicationError> handle(ChangePasswordCommand command);
    Result<User, ApplicationError> handle(AssignRoleCommand command);
    Result<User, ApplicationError> handle(RevokeRoleCommand command);
}
