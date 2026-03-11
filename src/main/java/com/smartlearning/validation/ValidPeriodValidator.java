package com.smartlearning.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

/**
 * Validator for ValidPeriod annotation
 * Validates that the period is one of: week, month, all
 */
public class ValidPeriodValidator implements ConstraintValidator<ValidPeriod, String> {

    private static final List<String> VALID_PERIODS = Arrays.asList("week", "month", "all");

    @Override
    public void initialize(ValidPeriod constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Null values are handled by default value in controller
        if (value == null || value.trim().isEmpty()) {
            return true;
        }

        // Check if the period is in the valid list (case-insensitive)
        return VALID_PERIODS.contains(value.toLowerCase().trim());
    }
}
