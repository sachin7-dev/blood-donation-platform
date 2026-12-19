package com.blooddonation.backend.validation;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Shared validation and normalization helpers for incoming API payloads and path parameters.
 */
public final class InputValidator {

    public static final List<String> BLOOD_GROUPS_ORDERED = List.of(
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    );

    private static final Set<String> VALID_BLOOD_GROUPS = Set.copyOf(BLOOD_GROUPS_ORDERED);

    private static final Set<String> VALID_URGENCIES = Set.of(
            "LOW", "MEDIUM", "HIGH"
    );

    private static final Set<String> VALID_REQUEST_STATUSES = Set.of(
            "OPEN", "FULFILLED", "CANCELLED"
    );

    private static final Set<String> VALID_DISPATCH_STATUSES = Set.of(
            "CONTACTED", "CONFIRMED", "COMPLETED", "DECLINED"
    );

    private InputValidator() {
    }

    /**
     * Ensures a string field is non-null and non-blank, returning its trimmed value.
     */
    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " is required"
            );
        }
        return value.trim();
    }

    /**
     * Returns trimmed text if non-blank, or null otherwise.
     */
    public static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /**
     * Trims optional text and enforces an upper length limit when present.
     */
    public static String normalizeOptionalText(String value, String fieldName, int maxLength) {
        String trimmed = trimToNull(value);
        if (trimmed != null && trimmed.length() > maxLength) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must be at most " + maxLength + " characters"
            );
        }
        return trimmed;
    }

    /**
     * Validates that an optional date is not in the future.
     */
    public static LocalDate validateNotFutureDate(LocalDate date, String fieldName) {
        if (date != null && date.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " cannot be in the future"
            );
        }
        return date;
    }

    /**
     * Validates and normalizes a blood group string to uppercase.
     */
    public static String normalizeBloodGroup(String bloodGroup) {
        return normalizeAllowedValue(bloodGroup, "bloodGroup", VALID_BLOOD_GROUPS);
    }

    /**
     * Validates and normalizes an urgency level string to uppercase.
     */
    public static String normalizeUrgency(String urgency) {
        return normalizeAllowedValue(urgency, "urgency", VALID_URGENCIES);
    }

    /**
     * Validates and normalizes a blood request status string to uppercase.
     */
    public static String normalizeRequestStatus(String status) {
        return normalizeAllowedValue(status, "status", VALID_REQUEST_STATUSES);
    }

    /**
     * Validates and normalizes a dispatch status string to uppercase.
     */
    public static String normalizeDispatchStatus(String status) {
        return normalizeAllowedValue(status, "status", VALID_DISPATCH_STATUSES);
    }

    /**
     * Validates requested blood units (defaults to 1 when omitted, must be between 1 and 20).
     */
    public static int normalizeUnitsNeeded(Integer unitsNeeded) {
        if (unitsNeeded == null) {
            return 1;
        }
        if (unitsNeeded < 1 || unitsNeeded > 20) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "unitsNeeded must be between 1 and 20"
            );
        }
        return unitsNeeded;
    }

    private static String normalizeAllowedValue(String rawValue, String fieldName, Set<String> allowedValues) {
        String normalized = requireNonBlank(rawValue, fieldName).toUpperCase();
        if (!allowedValues.contains(normalized)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid " + fieldName + ": " + normalized
            );
        }
        return normalized;
    }
}
