package com.freelancepilot.infrastructure.web.error;

import com.freelancepilot.domain.exception.EmailAlreadyUsedException;
import com.freelancepilot.domain.exception.InvalidCredentialsException;
import com.freelancepilot.domain.exception.MissionNotFoundException;
import com.freelancepilot.domain.exception.PlanLimitReachedException;
import com.freelancepilot.domain.exception.ProfileNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailAlreadyUsedException.class)
    public ResponseEntity<ApiError> handleEmailUsed(EmailAlreadyUsedException ex) {
        return build(HttpStatus.CONFLICT, "EMAIL_ALREADY_USED", ex.getMessage(), List.of());
    }

    @ExceptionHandler({InvalidCredentialsException.class, BadCredentialsException.class})
    public ResponseEntity<ApiError> handleInvalidCredentials(Exception ex) {
        return build(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid email or password", List.of());
    }

    @ExceptionHandler(ProfileNotFoundException.class)
    public ResponseEntity<ApiError> handleProfileNotFound(ProfileNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "PROFILE_NOT_FOUND", ex.getMessage(), List.of());
    }

    @ExceptionHandler(MissionNotFoundException.class)
    public ResponseEntity<ApiError> handleMissionNotFound(MissionNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "MISSION_NOT_FOUND", ex.getMessage(), List.of());
    }

    @ExceptionHandler(PlanLimitReachedException.class)
    public ResponseEntity<ApiError> handlePlanLimit(PlanLimitReachedException ex) {
        return build(HttpStatus.PAYMENT_REQUIRED, "PLAN_LIMIT_REACHED", ex.getMessage(), List.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex) {
        return build(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "Access denied", List.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex) {
        return build(HttpStatus.BAD_REQUEST, "BAD_REQUEST", ex.getMessage(), List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        List<ApiError.FieldError> fields = new ArrayList<>();
        ex.getBindingResult().getFieldErrors().forEach(f ->
                fields.add(new ApiError.FieldError(f.getField(), f.getDefaultMessage())));
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Validation failed", fields);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraint(ConstraintViolationException ex) {
        List<ApiError.FieldError> fields = new ArrayList<>();
        ex.getConstraintViolations().forEach(v ->
                fields.add(new ApiError.FieldError(v.getPropertyPath().toString(), v.getMessage())));
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Validation failed", fields);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Unexpected server error", List.of());
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String code, String message, List<ApiError.FieldError> fields) {
        return ResponseEntity.status(status).body(
                new ApiError(Instant.now(), status.value(), code, message, fields));
    }
}
