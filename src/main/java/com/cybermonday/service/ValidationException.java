package com.cybermonday.service;

/**
 * Thrown when business or input validation rules fail.
 */
public class ValidationException extends Exception {

    public ValidationException(String message) {
        super(message);
    }
}
