package com.bancaapple.exception;

/**
 * Eccezione per errori del database
 */
public class DatabaseException extends Exception {
    
    public DatabaseException() {
        super("Errore nell'accesso al database");
    }
    
    public DatabaseException(String message) {
        super(message);
    }
    
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
