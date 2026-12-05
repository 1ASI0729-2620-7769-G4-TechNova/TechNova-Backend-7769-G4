package com.technova.washtrack.iam.domain.model.aggregates;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.technova.washtrack.iam.domain.model.entities.Role;
import com.technova.washtrack.iam.domain.model.entities.RoleAssignment;
import com.technova.washtrack.iam.domain.model.valueobjects.AccountType;
import com.technova.washtrack.iam.domain.model.valueobjects.UserStatus;

import lombok.Getter;

/**
 * User aggregate root: a person who signs in with a username (the email) and a hashed password,
 * and holds roles through role assignments.
 */
@Getter
public class User {

    private Long id;
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private AccountType accountType;
    private String businessName;
    private UserStatus status;
    private List<RoleAssignment> assignments;

    public User(String username, String password, String firstName, String lastName,
            AccountType accountType, String businessName) {
        this.username = username;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.accountType = accountType != null ? accountType : AccountType.CLIENT;
        this.businessName = businessName != null ? businessName : "";
        this.status = UserStatus.ACTIVE;
        this.assignments = new ArrayList<>();
    }

    public User(String username, String password, String firstName, String lastName,
            AccountType accountType, String businessName, List<Role> roles) {
        this(username, password, firstName, lastName, accountType, businessName);
        addRoles(roles);
    }

    public static User reconstitute(Long id, String username, String password, String firstName, String lastName,
            AccountType accountType, String businessName, UserStatus status, List<RoleAssignment> assignments) {
        var user = new User(username, password, firstName, lastName, accountType, businessName);
        user.id = id;
        user.status = status;
        user.assignments = assignments != null ? new ArrayList<>(assignments) : new ArrayList<>();
        return user;
    }

    /** Roles currently assigned (revoked assignments are left out). */
    public Set<Role> getRoles() {
        return assignments.stream().filter(RoleAssignment::isActive).map(RoleAssignment::getRole)
                .collect(Collectors.toSet());
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    public User addRole(Role role) {
        if (!getRoles().contains(role)) {
            assignments.add(new RoleAssignment(role));
        }
        return this;
    }

    public User addRoles(List<Role> roles) {
        Role.validateRoleSet(roles).forEach(this::addRole);
        return this;
    }

    public Optional<RoleAssignment> findAssignment(Long assignmentId) {
        return assignments.stream().filter(a -> assignmentId.equals(a.getId())).findFirst();
    }

    public void updateProfile(String username, String firstName, String lastName, UserStatus status) {
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.status = status;
    }

    public void changePassword(String hashedPassword) {
        this.password = hashedPassword;
    }
}
