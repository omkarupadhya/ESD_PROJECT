package com.esd.academicerp.exception;

/** Uploaded photograph is missing, too large or not a real JPEG/PNG image -> HTTP 400. */
public class InvalidFileException extends RuntimeException {
    public InvalidFileException(String message) {
        super(message);
    }
}
