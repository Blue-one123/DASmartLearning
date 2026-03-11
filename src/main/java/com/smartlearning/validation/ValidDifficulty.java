package com.smartlearning.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom annotation to validate difficulty level
 * Valid difficulties are EASY, MEDIUM, HARD
 */
@Documented
@Constraint(validatedBy = ValidDifficultyValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDifficulty {
    
    String message() default "Độ khó không hợp lệ. Độ khó phải là EASY, MEDIUM hoặc HARD";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
