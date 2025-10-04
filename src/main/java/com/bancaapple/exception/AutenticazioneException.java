package com.bancaapple.exception;

/**
 * Eccezione lanciata per errori di autenticazione
 */
public class AutenticazioneException extends Exception {
    
    public AutenticazioneException() {
        super("Credenziali di accesso non valide");
    }
    
    public AutenticazioneException(String message) {
        super(message);
    }
    
    public AutenticazioneException(String message, Throwable cause) {
        super(message, cause);
    }
}
