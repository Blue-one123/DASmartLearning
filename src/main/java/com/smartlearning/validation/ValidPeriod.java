package com.smartlearning.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom annotation to validate period parameter
 * Valid periods are: week, month, all
 */
@Documented
@Constraint(validatedBy = ValidPeriodValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPeriod {
    
    String message() default "Khoảng thời gian không hợp lệ. Chỉ chấp nhận: week, month, all";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
