package com.smartlearning.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

/**
 * Validator for ValidCognitiveLevel annotation
 * Validates that the cognitive level is one of REMEMBER, UNDERSTAND, APPLY, or ANALYZE
 */
public class ValidCognitiveLevelValidator implements ConstraintValidator<ValidCognitiveLevel, String> {

    private static final List<String> VALID_COGNITIVE_LEVELS = Arrays.asList(
        "REMEMBER",    // Nhận biết
        "UNDERSTAND",  // Thông hiểu
        "APPLY",       // Vận dụng
        "ANALYZE"      // Vận dụng cao
    );

    @Override
    public void initialize(ValidCognitiveLevel constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Null values are handled by @NotNull or @NotBlank
        if (value == null || value.trim().isEmpty()) {
            return true;
        }

        // Check if the cognitive level is in the valid list (case-insensitive)
        return VALID_COGNITIVE_LEVELS.contains(value.trim().toUpperCase());
    }
}
