package com.bancaapple.exception;

/**
 * Eccezione lanciata quando si tenta di effettuare un versamento non valido
 */
public class VersamentoErratoException extends Exception {
    
    public VersamentoErratoException() {
        super("Importo di versamento non valido");
    }
    
    public VersamentoErratoException(String message) {
        super(message);
    }
    
    public VersamentoErratoException(String message, Throwable cause) {
        super(message, cause);
    }
}
