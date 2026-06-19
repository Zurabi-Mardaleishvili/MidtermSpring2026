package com.midterm.uno.persistence;

// Unchecked wrapper for persistence-layer failures (config, schema, queries).
public class PersistenceException extends RuntimeException {
    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }

    public PersistenceException(String message) {
        super(message);
    }
}
