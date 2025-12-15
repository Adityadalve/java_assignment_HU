package com.finbankx.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordPolicyValidator.class)
@Documented
public @interface PasswordPolicy {
    String message() default "Password does not meet policy requirements";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}




