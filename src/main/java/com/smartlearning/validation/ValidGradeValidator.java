package com.smartlearning.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

/**
 * Validator for ValidGrade annotation
 * Validates that the grade is between 1 and 12 for all school levels
 */
public class ValidGradeValidator implements ConstraintValidator<ValidGrade, String> {

    private static final List<String> VALID_GRADES = Arrays.asList(
        "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"
    );

    @Override
    public void initialize(ValidGrade constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Null values are handled by @NotNull or @NotBlank
        if (value == null || value.trim().isEmpty()) {
            return true;
        }

        // Check if the grade is in the valid list
        return VALID_GRADES.contains(value.trim());
    }
}
