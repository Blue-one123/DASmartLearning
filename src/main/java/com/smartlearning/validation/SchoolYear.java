package com.smartlearning.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom annotation to validate school year format and logic
 * Format: YYYY-YYYY (e.g., 2024-2025)
 * The second year must be exactly one year after the first year
 */
@Documented
@Constraint(validatedBy = SchoolYearValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface SchoolYear {
    
    String message() default "Năm học không hợp lệ. Định dạng phải là YYYY-YYYY và năm thứ hai phải lớn hơn năm thứ nhất đúng 1 năm";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
