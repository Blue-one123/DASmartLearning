package com.smartlearning.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom annotation to validate cognitive level based on Bloom's Taxonomy
 * Valid levels are REMEMBER, UNDERSTAND, APPLY, ANALYZE
 */
@Documented
@Constraint(validatedBy = ValidCognitiveLevelValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCognitiveLevel {
    
    String message() default "Mức độ tư duy không hợp lệ. Mức độ phải là REMEMBER, UNDERSTAND, APPLY hoặc ANALYZE";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
