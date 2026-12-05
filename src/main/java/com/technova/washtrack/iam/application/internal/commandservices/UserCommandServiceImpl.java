package com.technova.washtrack.iam.application.internal.commandservices;

import java.util.Optional;

import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.technova.washtrack.iam.application.commandservices.UserCommandService;
import com.technova.washtrack.iam.application.internal.outboundservices.hashing.HashingService;
import com.technova.washtrack.iam.application.internal.outboundservices.tokens.TokenService;
import com.technova.washtrack.iam.domain.model.aggregates.User;
import com.technova.washtrack.iam.domain.model.commands.AssignRoleCommand;
import com.technova.washtrack.iam.domain.model.commands.ChangePasswordCommand;
import com.technova.washtrack.iam.domain.model.commands.DeleteUserCommand;
import com.technova.washtrack.iam.domain.model.commands.RevokeRoleCommand;
import com.technova.washtrack.iam.domain.model.commands.SignInCommand;
import com.technova.washtrack.iam.domain.model.commands.SignUpCommand;
import com.technova.washtrack.iam.domain.model.commands.UpdateUserCommand;
import com.technova.washtrack.iam.domain.model.entities.Role;
import com.technova.washtrack.iam.domain.repositories.RoleRepository;
import com.technova.washtrack.iam.domain.repositories.UserRepository;
import com.technova.washtrack.shared.application.result.ApplicationError;
import com.technova.washtrack.shared.application.result.Result;

/**
 * User command service implementation: sign-in, sign-up and the administration of accounts and roles.
 */
@Service
public class UserCommandServiceImpl implements UserCommandService {

    private final UserRepository userRepository;
    private final HashingService hashingService;
    private final TokenService tokenService;
    private final RoleRepository roleRepository;

    public UserCommandServiceImpl(UserRepository userRepository, HashingService hashingService,
            TokenService tokenService, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.hashingService = hashingService;
        this.tokenService = tokenService;
        this.roleRepository = roleRepository;
    }

    @Override
    public Result<ImmutablePair<User, String>, ApplicationError> handle(SignInCommand command) {
        var user = userRepository.findByUsername(command.username());
        if (user.isEmpty()) {
            return Result.failure(ApplicationError.notFound("User", command.username()));
        }
        if (!hashingService.matches(command.password(), user.get().getPassword())) {
            return Result.failure(ApplicationError.validationError("credentials", "Invalid username or password"));
        }
        if (!user.get().isActive()) {
            return Result.failure(ApplicationError.businessRuleViolation("account-disabled",
                    "The account is " + user.get().getStatus()));
        }
        var token = tokenService.generateToken(user.get().getUsername());
        return Result.success(ImmutablePair.of(user.get(), token));
    }

    @Override
    @Transactional
    public Result<User, ApplicationError> handle(SignUpCommand command) {
        if (userRepository.existsByUsername(command.username())) {
            return Result.failure(ApplicationError.conflict("User", "Username already exists"));
        }
        var roles = Role.validateRoleSet(command.roles()).stream()
                .map(role -> roleRepository.findByName(role.getName()))
                .toList();
        if (roles.stream().anyMatch(Optional::isEmpty)) {
            return Result.failure(ApplicationError.notFound("Role", "one or more role names"));
        }
        var user = new User(command.username(), hashingService.encode(command.password()), command.firstName(),
                command.lastName(), command.accountType(), command.businessName(),
                roles.stream().map(Optional::get).toList());
        return Result.success(userRepository.save(user));
    }

    @Override
    @Transactional
    public Result<User, ApplicationError> handle(UpdateUserCommand command) {
        var user = userRepository.findById(command.userId());
        if (user.isEmpty()) {
            return Result.failure(ApplicationError.notFound("User", String.valueOf(command.userId())));
        }
        var usernameTaken = !user.get().getUsername().equals(command.username())
                && userRepository.existsByUsername(command.username());
        if (usernameTaken) {
            return Result.failure(ApplicationError.conflict("User", "Username already exists"));
        }
        user.get().updateProfile(command.username(), command.firstName(), command.lastName(), command.status());
        return Result.success(userRepository.save(user.get()));
    }

    @Override
    @Transactional
    public Result<Long, ApplicationError> handle(DeleteUserCommand command) {
        if (userRepository.findById(command.userId()).isEmpty()) {
            return Result.failure(ApplicationError.notFound("User", String.valueOf(command.userId())));
        }
        userRepository.deleteById(command.userId());
        return Result.success(command.userId());
    }

    @Override
    @Transactional
    public Result<User, ApplicationError> handle(ChangePasswordCommand command) {
        var user = userRepository.findById(command.userId());
        if (user.isEmpty()) {
            return Result.failure(ApplicationError.notFound("User", String.valueOf(command.userId())));
        }
        if (!user.get().getUsername().equals(command.requesterUsername())) {
            return Result.failure(ApplicationError.forbidden("Only the owner of the account can change its password"));
        }
        if (!hashingService.matches(command.currentPassword(), user.get().getPassword())) {
            return Result.failure(ApplicationError.validationError("currentPassword", "current-password-wrong"));
        }
        if (command.currentPassword().equals(command.newPassword())) {
            return Result.failure(ApplicationError.validationError("newPassword", "same-password"));
        }
        user.get().changePassword(hashingService.encode(command.newPassword()));
        return Result.success(userRepository.save(user.get()));
    }

    @Override
    @Transactional
    public Result<User, ApplicationError> handle(AssignRoleCommand command) {
        var user = userRepository.findById(command.userId());
        if (user.isEmpty()) {
            return Result.failure(ApplicationError.notFound("User", String.valueOf(command.userId())));
        }
        var role = roleRepository.findById(command.roleId());
        if (role.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Role", String.valueOf(command.roleId())));
        }
        if (user.get().getRoles().contains(role.get())) {
            return Result.failure(ApplicationError.conflict("RoleAssignment", "The user already holds that role"));
        }
        user.get().addRole(role.get());
        return Result.success(userRepository.save(user.get()));
    }

    @Override
    @Transactional
    public Result<User, ApplicationError> handle(RevokeRoleCommand command) {
        var user = userRepository.findByAssignmentId(command.assignmentId());
        var assignment = user.flatMap(u -> u.findAssignment(command.assignmentId()));
        if (assignment.isEmpty()) {
            return Result.failure(ApplicationError.notFound("RoleAssignment", String.valueOf(command.assignmentId())));
        }
        assignment.get().revoke();
        return Result.success(userRepository.save(user.get()));
    }
}
