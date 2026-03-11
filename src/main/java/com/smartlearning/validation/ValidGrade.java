package com.smartlearning.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom annotation to validate grade level
 * Valid grades are 1-12 for all school levels (elementary, middle, high school)
 */
@Documented
@Constraint(validatedBy = ValidGradeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidGrade {
    
    String message() default "Khối học không hợp lệ. Khối phải từ 1 đến 12";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
