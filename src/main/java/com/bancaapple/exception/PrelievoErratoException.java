package com.bancaapple.exception;

/**
 * Eccezione lanciata quando si tenta di effettuare un prelievo non valido
 */
public class PrelievoErratoException extends Exception {
    
    public PrelievoErratoException() {
        super("Importo di prelievo non valido o saldo insufficiente");
    }
    
    public PrelievoErratoException(String message) {
        super(message);
    }
    
    public PrelievoErratoException(String message, Throwable cause) {
        super(message, cause);
    }
}
