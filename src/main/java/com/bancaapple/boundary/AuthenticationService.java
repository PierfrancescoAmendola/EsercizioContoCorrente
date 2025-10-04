package com.bancaapple.boundary;

import com.bancaapple.dao.UserDAO;
import com.bancaapple.dao.impl.UserDAOImpl;
import com.bancaapple.entity.User;
import com.bancaapple.exception.AutenticazioneException;
import com.bancaapple.exception.DatabaseException;
import com.bancaapple.util.PasswordUtil;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Servizio per gestione autenticazione e autorizzazione
 * Boundary Pattern per separare logica di business dall'interfaccia utente
 */
public class AuthenticationService {
    
    private final UserDAO userDAO;
    private User currentUser;
    
    public AuthenticationService() {
        this.userDAO = new UserDAOImpl();
    }
    
    /**
     * Effettua il login di un utente
     * @param username Nome utente
     * @param password Password in chiaro
     * @return L'utente autenticato
     * @throws AutenticazioneException Se le credenziali non sono valide
     */
    public User login(String username, String password) throws AutenticazioneException {
        try {
            // Validazione input
            if (username == null || username.trim().isEmpty()) {
                throw new AutenticazioneException("Nome utente richiesto");
            }
            
            if (password == null || password.trim().isEmpty()) {
                throw new AutenticazioneException("Password richiesta");
            }
            
            // Cerca l'utente nel database
            Optional<User> userOpt = userDAO.findByUsername(username.trim());
            
            if (userOpt.isEmpty()) {
                throw new AutenticazioneException("Nome utente o password non validi");
            }
            
            User user = userOpt.get();
            
            // Verifica se l'utente è attivo
            if (!user.isActive()) {
                throw new AutenticazioneException("Account disattivato. Contatta l'amministratore");
            }
            
            // Verifica la password
            if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                throw new AutenticazioneException("Nome utente o password non validi");
            }
            
            // Aggiorna ultimo login
            userDAO.updateLastLogin(user.getId());
            user.setLastLogin(LocalDateTime.now());
            
            // Imposta utente corrente
            this.currentUser = user;
            
            System.out.println("✅ Login effettuato con successo per: " + username);
            return user;
            
        } catch (DatabaseException e) {
            // Debug: stampiamo lo stacktrace per capire eventuali problemi con il DB
            System.err.println("[AuthenticationService] Errore DB durante login: " + e.getMessage());
            e.printStackTrace();
            throw new AutenticazioneException("Errore del sistema durante l'autenticazione", e);
        }
    }
    
    /**
     * Registra un nuovo utente
     * @param username Nome utente
     * @param password Password in chiaro
     * @param email Email
     * @return L'utente creato
     * @throws AutenticazioneException Se la registrazione fallisce
     */
    public User register(String username, String password, String email) throws AutenticazioneException {
        try {
            // Validazione input
            validateRegistrationInput(username, password, email);
            
            // Verifica se username o email esistono già
            if (userDAO.existsByUsername(username.trim())) {
                throw new AutenticazioneException("Nome utente già in uso");
            }
            
            if (userDAO.existsByEmail(email.trim().toLowerCase())) {
                throw new AutenticazioneException("Email già registrata");
            }
            
            // Crea nuovo utente
            String passwordHash = PasswordUtil.hashPassword(password);
            User newUser = new User(username.trim(), passwordHash, email.trim().toLowerCase());
            
            // Salva nel database
            User savedUser = userDAO.save(newUser);
            
            System.out.println("✅ Utente registrato con successo: " + username);
            return savedUser;
            
        } catch (DatabaseException e) {
            throw new AutenticazioneException("Errore del sistema durante la registrazione", e);
        }
    }
    
    /**
     * Effettua il logout dell'utente corrente
     */
    public void logout() {
        if (currentUser != null) {
            System.out.println("👋 Logout effettuato per: " + currentUser.getUsername());
            this.currentUser = null;
        }
    }
    
    /**
     * Verifica se un utente è autenticato
     * @return true se c'è un utente autenticato
     */
    public boolean isAuthenticated() {
        return currentUser != null;
    }
    
    /**
     * Ottiene l'utente correntemente autenticato
     * @return L'utente corrente o null se non autenticato
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Cambia la password dell'utente corrente
     * @param oldPassword Vecchia password
     * @param newPassword Nuova password
     * @throws AutenticazioneException Se il cambio password fallisce
     */
    public void changePassword(String oldPassword, String newPassword) throws AutenticazioneException {
        if (!isAuthenticated()) {
            throw new AutenticazioneException("Devi essere autenticato per cambiare la password");
        }
        
        try {
            // Verifica vecchia password
            if (!PasswordUtil.verifyPassword(oldPassword, currentUser.getPasswordHash())) {
                throw new AutenticazioneException("Password corrente non corretta");
            }
            
            // Valida nuova password
            if (newPassword == null || newPassword.length() < 6) {
                throw new AutenticazioneException("La nuova password deve essere di almeno 6 caratteri");
            }
            
            // Aggiorna password
            String newPasswordHash = PasswordUtil.hashPassword(newPassword);
            currentUser.setPasswordHash(newPasswordHash);
            
            userDAO.update(currentUser);
            
            System.out.println("✅ Password cambiata con successo");
            
        } catch (DatabaseException e) {
            throw new AutenticazioneException("Errore del sistema durante il cambio password", e);
        }
    }
    
    /**
     * Valida i dati di registrazione
     */
    private void validateRegistrationInput(String username, String password, String email) throws AutenticazioneException {
        if (username == null || username.trim().isEmpty()) {
            throw new AutenticazioneException("Nome utente richiesto");
        }
        
        if (username.trim().length() < 3) {
            throw new AutenticazioneException("Il nome utente deve essere di almeno 3 caratteri");
        }
        
        if (password == null || password.length() < 6) {
            throw new AutenticazioneException("La password deve essere di almeno 6 caratteri");
        }
        
        if (email == null || email.trim().isEmpty()) {
            throw new AutenticazioneException("Email richiesta");
        }
        
        if (!isValidEmail(email.trim())) {
            throw new AutenticazioneException("Formato email non valido");
        }
    }
    
    /**
     * Valida il formato dell'email
     */
    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    }
}
