package com.smartlearning.util;

import org.owasp.html.HtmlPolicyBuilder;
import org.owasp.html.PolicyFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

/**
 * Utility class for sanitizing question content and detailed answers
 * to prevent XSS attacks while preserving safe HTML formatting.
 * 
 * Requirements: 10.1
 */
@Component
public class QuestionSanitizer {
    
    // Policy that allows safe HTML tags commonly used in educational content
    private static final PolicyFactory QUESTION_POLICY = new HtmlPolicyBuilder()
        // Allow basic text formatting
        .allowElements("b", "i", "u", "em", "strong", "sup", "sub", "br", "p", "div", "span")
        // Allow lists
        .allowElements("ul", "ol", "li")
        // Allow safe attributes for styling
        .allowAttributes("class").onElements("span", "div", "p")
        // Allow mathematical notation (common in educational content)
        .allowElements("math", "mrow", "mi", "mn", "mo", "msup", "msub", "mfrac")
        .toFactory();
    
    // Stricter policy for detailed answers that may contain more complex HTML
    private static final PolicyFactory DETAILED_ANSWER_POLICY = new HtmlPolicyBuilder()
        // Allow basic text formatting
        .allowElements("b", "i", "u", "em", "strong", "sup", "sub", "br", "p", "div", "span", "h1", "h2", "h3", "h4")
        // Allow lists
        .allowElements("ul", "ol", "li")
        // Allow tables for structured content
        .allowElements("table", "thead", "tbody", "tr", "th", "td")
        // Allow safe attributes
        .allowAttributes("class").onElements("span", "div", "p", "table", "tr", "td", "th")
        // Allow mathematical notation
        .allowElements("math", "mrow", "mi", "mn", "mo", "msup", "msub", "mfrac", "msqrt", "mroot")
        // Allow code blocks for programming examples
        .allowElements("code", "pre")
        .toFactory();
    
    /**
     * Sanitize question content to prevent XSS attacks
     * Allows safe HTML formatting commonly used in educational content
     * 
     * @param content The question content to sanitize
     * @return Sanitized content with dangerous HTML removed
     */
    public String sanitizeQuestionContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            return content;
        }
        
        // Apply HTML sanitization policy
        String sanitized = QUESTION_POLICY.sanitize(content);
        
        // Decode HTML entities that were encoded by sanitizer
        // This preserves special characters like +, =, etc. while still being safe
        sanitized = HtmlUtils.htmlUnescape(sanitized);
        
        // Additional cleanup
        sanitized = sanitized.trim();
        
        // Remove null bytes
        sanitized = sanitized.replace("\0", "");
        
        return sanitized;
    }
    
    /**
     * Sanitize detailed answer content
     * Allows more HTML elements than question content for rich explanations
     * 
     * @param detailedAnswer The detailed answer content to sanitize
     * @return Sanitized detailed answer with dangerous HTML removed
     */
    public String sanitizeDetailedAnswer(String detailedAnswer) {
        if (detailedAnswer == null || detailedAnswer.trim().isEmpty()) {
            return detailedAnswer;
        }
        
        // Apply HTML sanitization policy
        String sanitized = DETAILED_ANSWER_POLICY.sanitize(detailedAnswer);
        
        // Decode HTML entities that were encoded by sanitizer
        sanitized = HtmlUtils.htmlUnescape(sanitized);
        
        // Additional cleanup
        sanitized = sanitized.trim();
        
        // Remove null bytes
        sanitized = sanitized.replace("\0", "");
        
        return sanitized;
    }
    
    /**
     * Sanitize option content (for MCQ options)
     * Uses the same policy as question content
     * 
     * @param optionContent The option content to sanitize
     * @return Sanitized option content
     */
    public String sanitizeOptionContent(String optionContent) {
        return sanitizeQuestionContent(optionContent);
    }
    
    /**
     * Sanitize explanation text
     * Uses the detailed answer policy for rich content
     * 
     * @param explanation The explanation text to sanitize
     * @return Sanitized explanation
     */
    public String sanitizeExplanation(String explanation) {
        return sanitizeDetailedAnswer(explanation);
    }
    
    /**
     * Decode HTML entities in existing content
     * Use this to fix data that was previously encoded
     * 
     * @param content The content with HTML entities
     * @return Decoded content
     */
    public String decodeHtmlEntities(String content) {
        if (content == null || content.trim().isEmpty()) {
            return content;
        }
        return HtmlUtils.htmlUnescape(content);
    }
}
