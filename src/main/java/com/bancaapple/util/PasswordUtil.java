package com.bancaapple.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Utility per gestione sicura delle password usando BCrypt
 */
public class PasswordUtil {
    
    private static final int BCRYPT_ROUNDS = 12;
    
    /**
     * Genera un hash sicuro della password
     * @param password La password in chiaro
     * @return L'hash della password
     */
    public static String hashPassword(String password) {
        return BCrypt.withDefaults().hashToString(BCRYPT_ROUNDS, password.toCharArray());
    }
    
    /**
     * Verifica se una password corrisponde all'hash
     * @param password La password in chiaro
     * @param hash L'hash memorizzato
     * @return true se la password è corretta
     */
    public static boolean verifyPassword(String password, String hash) {
        BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), hash);
        return result.verified;
    }
    
    /**
     * Genera una password casuale
     * @param length La lunghezza della password
     * @return Una password casuale
     */
    public static String generateRandomPassword(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        StringBuilder password = new StringBuilder();
        
        for (int i = 0; i < length; i++) {
            int index = (int) (Math.random() * chars.length());
            password.append(chars.charAt(index));
        }
        
        return password.toString();
    }
    
    /**
     * Valida la forza di una password
     * @param password La password da validare
     * @return Un punteggio da 0 (debole) a 4 (molto forte)
     */
    public static int getPasswordStrength(String password) {
        if (password == null) return 0;
        
        int score = 0;
        
        // Lunghezza minima
        if (password.length() >= 8) score++;
        
        // Contiene lettere minuscole
        if (password.matches(".*[a-z].*")) score++;
        
        // Contiene lettere maiuscole
        if (password.matches(".*[A-Z].*")) score++;
        
        // Contiene numeri
        if (password.matches(".*\\d.*")) score++;
        
        // Contiene caratteri speciali
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) score++;
        
        return Math.min(score, 4);
    }
    
    /**
     * Ottiene una descrizione testuale della forza della password
     * @param password La password da valutare
     * @return Descrizione della forza
     */
    public static String getPasswordStrengthDescription(String password) {
        int strength = getPasswordStrength(password);
        
        switch (strength) {
            case 0:
            case 1: return "Molto debole";
            case 2: return "Debole";
            case 3: return "Buona";
            case 4: return "Forte";
            default: return "Sconosciuta";
        }
    }
}
