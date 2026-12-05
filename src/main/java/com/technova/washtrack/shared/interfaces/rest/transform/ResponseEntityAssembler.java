package com.technova.washtrack.shared.interfaces.rest.transform;

import java.util.function.Function;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import com.technova.washtrack.shared.application.result.ApplicationError;
import com.technova.washtrack.shared.application.result.Result;

/**
 * Turns a {@link Result} into a response: the resource on success, a problem detail on failure.
 */
public final class ResponseEntityAssembler {

    private ResponseEntityAssembler() {
    }

    public static <T, R> ResponseEntity<?> toResponseEntityFromResult(Result<T, ApplicationError> result,
            Function<T, R> successResourceAssembler, HttpStatusCode successStatus) {
        return result.fold(
                value -> new ResponseEntity<>(successResourceAssembler.apply(value), successStatus),
                ResponseEntityAssembler::toResponseFromApplicationError);
    }

    public static ResponseEntity<ProblemDetail> toResponseFromApplicationError(ApplicationError error) {
        var problem = ProblemDetail.forStatusAndDetail(toStatusFromErrorCode(error.code()),
                error.details() != null ? error.details() : error.message());
        problem.setTitle(error.message());
        problem.setProperty("code", error.code());
        return ResponseEntity.status(problem.getStatus()).body(problem);
    }

    static HttpStatusCode toStatusFromErrorCode(String code) {
        return switch (code) {
            case "VALIDATION_ERROR" -> HttpStatus.BAD_REQUEST;
            case "FORBIDDEN" -> HttpStatus.FORBIDDEN;
            case "BUSINESS_RULE_VIOLATION" -> HttpStatus.UNPROCESSABLE_CONTENT;
            case String s when s.endsWith("_NOT_FOUND") -> HttpStatus.NOT_FOUND;
            case String s when s.endsWith("_CONFLICT") -> HttpStatus.CONFLICT;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
