package com.esd.academicerp.exception;

/** A request is well-formed but breaks a business rule -> HTTP 422. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
