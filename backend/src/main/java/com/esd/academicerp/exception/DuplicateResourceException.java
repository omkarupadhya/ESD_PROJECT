package com.esd.academicerp.exception;

/** A unique value (e.g. e-mail) is already in use -> HTTP 409. */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
