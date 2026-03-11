package com.smartlearning.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

/**
 * Validator for ValidDifficulty annotation
 * Validates that the difficulty is one of EASY, MEDIUM, or HARD
 */
public class ValidDifficultyValidator implements ConstraintValidator<ValidDifficulty, String> {

    private static final List<String> VALID_DIFFICULTIES = Arrays.asList("EASY", "MEDIUM", "HARD");

    @Override
    public void initialize(ValidDifficulty constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Null values are handled by @NotNull or @NotBlank
        if (value == null || value.trim().isEmpty()) {
            return true;
        }

        // Check if the difficulty is in the valid list (case-insensitive)
        return VALID_DIFFICULTIES.contains(value.trim().toUpperCase());
    }
}
