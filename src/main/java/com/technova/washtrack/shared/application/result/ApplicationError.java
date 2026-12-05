package com.technova.washtrack.shared.application.result;

/**
 * Error returned by an application service inside a failed {@link Result}.
 * The code decides the HTTP status (see ResponseEntityAssembler).
 */
public record ApplicationError(String code, String message, String details) {

    public static ApplicationError validationError(String fieldOrConcept, String reason) {
        return new ApplicationError("VALIDATION_ERROR", "Validation failed: %s".formatted(fieldOrConcept), reason);
    }

    public static ApplicationError notFound(String resourceType, String identifier) {
        return new ApplicationError("%s_NOT_FOUND".formatted(resourceType.toUpperCase()),
                "%s not found: %s".formatted(resourceType, identifier), null);
    }

    public static ApplicationError businessRuleViolation(String rule, String reason) {
        return new ApplicationError("BUSINESS_RULE_VIOLATION", "Business rule violation: %s".formatted(rule), reason);
    }

    public static ApplicationError conflict(String resource, String reason) {
        return new ApplicationError("%s_CONFLICT".formatted(resource.toUpperCase()),
                "Conflict with %s".formatted(resource), reason);
    }

    public static ApplicationError forbidden(String reason) {
        return new ApplicationError("FORBIDDEN", "Operation not allowed", reason);
    }
}
