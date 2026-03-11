package com.smartlearning.util;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Utility class for sanitizing user inputs to prevent security vulnerabilities
 */
@Component
public class InputSanitizer {
    
    // Pattern for valid class codes (8 uppercase alphanumeric characters)
    private static final Pattern CLASS_CODE_PATTERN = Pattern.compile("^[A-Z0-9]{8}$");
    
    // Pattern for potentially dangerous characters in search queries
    private static final Pattern DANGEROUS_CHARS_PATTERN = Pattern.compile("[<>\"'%;()&+]");
    
    // Maximum length for search queries
    private static final int MAX_SEARCH_LENGTH = 100;
    
    /**
     * Sanitize search query by removing dangerous characters and limiting length
     * @param search The search query to sanitize
     * @return Sanitized search query
     */
    public String sanitizeSearchQuery(String search) {
        if (search == null || search.trim().isEmpty()) {
            return "";
        }
        
        // Trim whitespace
        String sanitized = search.trim();
        
        // Limit length
        if (sanitized.length() > MAX_SEARCH_LENGTH) {
            sanitized = sanitized.substring(0, MAX_SEARCH_LENGTH);
        }
        
        // Remove dangerous characters that could be used for injection
        sanitized = DANGEROUS_CHARS_PATTERN.matcher(sanitized).replaceAll("");
        
        // Remove multiple spaces
        sanitized = sanitized.replaceAll("\\s+", " ");
        
        return sanitized;
    }
    
    /**
     * Validate class code format
     * @param classCode The class code to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidClassCode(String classCode) {
        if (classCode == null) {
            return false;
        }
        return CLASS_CODE_PATTERN.matcher(classCode).matches();
    }
    
    /**
     * Sanitize general text input by removing dangerous characters
     * @param input The input to sanitize
     * @return Sanitized input
     */
    public String sanitizeTextInput(String input) {
        if (input == null) {
            return null;
        }
        
        // Trim whitespace
        String sanitized = input.trim();
        
        // Remove null bytes
        sanitized = sanitized.replace("\0", "");
        
        // Remove control characters except newline and tab
        sanitized = sanitized.replaceAll("[\\p{Cntrl}&&[^\n\t]]", "");
        
        return sanitized;
    }
    
    /**
     * Validate and sanitize numeric ID
     * @param id The ID to validate
     * @return true if valid positive number, false otherwise
     */
    public boolean isValidId(Long id) {
        return id != null && id > 0;
    }
}
