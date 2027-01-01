package org.example.repository;

/** The requested operation did not finish. Absence is a successful read. */
public final class DataAccessException extends RuntimeException {
    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
