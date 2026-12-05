package com.esd.academicerp.exception;

/** The server could not write/read a file on disk -> HTTP 500 with a clear message. */
public class FileStorageException extends RuntimeException {
    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
