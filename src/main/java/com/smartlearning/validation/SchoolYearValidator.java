package com.smartlearning.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator for SchoolYear annotation
 * Validates that the school year format is YYYY-YYYY and the second year is exactly one year after the first
 */
public class SchoolYearValidator implements ConstraintValidator<SchoolYear, String> {

    @Override
    public void initialize(SchoolYear constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Null values are handled by @NotNull or @NotBlank
        if (value == null || value.trim().isEmpty()) {
            return true;
        }

        // Check format: YYYY-YYYY
        if (!value.matches("^\\d{4}-\\d{4}$")) {
            return false;
        }

        try {
            String[] years = value.split("-");
            int firstYear = Integer.parseInt(years[0]);
            int secondYear = Integer.parseInt(years[1]);

            // Validate that second year is exactly one year after first year
            if (secondYear != firstYear + 1) {
                return false;
            }

            // Validate reasonable year range (e.g., between 2000 and 2100)
            if (firstYear < 2000 || firstYear > 2100) {
                return false;
            }

            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
