package com.smartlearning.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom annotation to validate question type
 * Valid types are MULTIPLE_CHOICE, TRUE_FALSE, SHORT_ANSWER, FILL_BLANK, MATCHING, DRAG_DROP
 */
@Documented
@Constraint(validatedBy = ValidQuestionTypeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidQuestionType {
    
    String message() default "Loại câu hỏi không hợp lệ. Loại phải là MULTIPLE_CHOICE, TRUE_FALSE, SHORT_ANSWER, FILL_BLANK, MATCHING hoặc DRAG_DROP";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
