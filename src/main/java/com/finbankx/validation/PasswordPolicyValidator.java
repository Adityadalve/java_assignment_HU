package com.finbankx.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Value;

public class PasswordPolicyValidator implements ConstraintValidator<PasswordPolicy, String> {
    
    @Value("${password.policy.min-length:8}")
    private int minLength;
    
    @Value("${password.policy.require-uppercase:true}")
    private boolean requireUppercase;
    
    @Value("${password.policy.require-lowercase:true}")
    private boolean requireLowercase;
    
    @Value("${password.policy.require-digit:true}")
    private boolean requireDigit;
    
    @Value("${password.policy.require-special-char:true}")
    private boolean requireSpecialChar;
    
    @Override
    public void initialize(PasswordPolicy constraintAnnotation) {
        // Initialization if needed
    }
    
    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        
        context.disableDefaultConstraintViolation();
        boolean valid = true;
        
        if (password.length() < minLength) {
            context.buildConstraintViolationWithTemplate(
                "Password must be at least " + minLength + " characters long"
            ).addConstraintViolation();
            valid = false;
        }
        
        if (requireUppercase && !password.matches(".*[A-Z].*")) {
            context.buildConstraintViolationWithTemplate(
                "Password must contain at least one uppercase letter"
            ).addConstraintViolation();
            valid = false;
        }
        
        if (requireLowercase && !password.matches(".*[a-z].*")) {
            context.buildConstraintViolationWithTemplate(
                "Password must contain at least one lowercase letter"
            ).addConstraintViolation();
            valid = false;
        }
        
        if (requireDigit && !password.matches(".*[0-9].*")) {
            context.buildConstraintViolationWithTemplate(
                "Password must contain at least one digit"
            ).addConstraintViolation();
            valid = false;
        }
        
        if (requireSpecialChar && !password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            context.buildConstraintViolationWithTemplate(
                "Password must contain at least one special character"
            ).addConstraintViolation();
            valid = false;
        }
        
        return valid;
    }
}




