package com.smartlearning.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

/**
 * Validator for ValidQuestionType annotation
 * Validates that the question type is one of the supported types
 */
public class ValidQuestionTypeValidator implements ConstraintValidator<ValidQuestionType, String> {

    private static final List<String> VALID_QUESTION_TYPES = Arrays.asList(
        "MULTIPLE_CHOICE",  // Trắc nghiệm
        "TRUE_FALSE",       // Đúng/Sai
        "SHORT_ANSWER",     // Tự luận ngắn
        "FILL_BLANK",       // Điền vào chỗ trống
        "MATCHING",         // Nối
        "DRAG_DROP"         // Kéo thả
    );

    @Override
    public void initialize(ValidQuestionType constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Null values are handled by @NotNull or @NotBlank
        if (value == null || value.trim().isEmpty()) {
            return true;
        }

        // Check if the question type is in the valid list (case-insensitive)
        return VALID_QUESTION_TYPES.contains(value.trim().toUpperCase());
    }
}
