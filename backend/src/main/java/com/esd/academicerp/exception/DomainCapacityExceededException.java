package com.esd.academicerp.exception;

/** All seats of the selected domain are taken -> HTTP 409. */
public class DomainCapacityExceededException extends RuntimeException {
    public DomainCapacityExceededException(String message) {
        super(message);
    }
}
