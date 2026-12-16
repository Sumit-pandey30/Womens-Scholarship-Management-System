package com.wscholars.scholarship.exception;

/**
 * Custom domain exception for validation and business rule violations.
 */
public class ScholarshipException extends RuntimeException {

    public ScholarshipException(String message) {
        super(message);
    }

    public ScholarshipException(String message, Throwable cause) {
        super(message, cause);
    }
}
