package com.bancaapple.api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bancaapple.dao.UserDAO;
import com.bancaapple.entity.User;
import com.bancaapple.exception.AutenticazioneException;
import com.bancaapple.util.PasswordUtil;
import com.bancaapple.api.dto.UserDTO;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Servizio per la gestione dell'autenticazione tramite API
 */
@Service
public class ApiAuthService {

    @Autowired
    private UserDAO userDAO;
    
    /**
     * Autentica un utente e genera un token
     * @param username nome utente
     * @param password password
     * @return DTO con informazioni utente e token
     * @throws AutenticazioneException se le credenziali non sono valide
     */
    public UserDTO login(String username, String password) throws AutenticazioneException {
        User user = userDAO.findByUsername(username);
        
        if (user == null) {
            throw new AutenticazioneException("Utente non trovato");
        }
        
        if (!PasswordUtil.checkPassword(password, user.getPassword())) {
            throw new AutenticazioneException("Password non valida");
        }
        
        // Crea e restituisce il DTO con token
        return createUserDTO(user);
    }
    
    /**
     * Registra un nuovo utente
     * @param userDTO dati del nuovo utente
     * @return DTO con informazioni utente e token
     * @throws Exception se la registrazione fallisce
     */
    public UserDTO register(UserDTO userDTO) throws Exception {
        // Verifica se l'utente esiste già
        User existingUser = userDAO.findByUsername(userDTO.getUsername());
        if (existingUser != null) {
            throw new Exception("Username già in uso");
        }
        
        // Crea il nuovo utente
        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setEmail(userDTO.getEmail());
        user.setPassword(PasswordUtil.hashPassword(userDTO.getPassword()));
        user.setIdPersona(userDTO.getIdPersona());
        
        // Salva l'utente
        userDAO.save(user);
        
        // Crea e restituisce il DTO con token
        return createUserDTO(user);
    }
    
    /**
     * Converte un'entità User in UserDTO e genera un token
     */
    private UserDTO createUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setIdPersona(user.getIdPersona());
        
        // Genera un token semplice (in un sistema reale usare JWT)
        String tokenData = user.getUsername() + ":" + System.currentTimeMillis();
        String token = Base64.getEncoder().encodeToString(tokenData.getBytes(StandardCharsets.UTF_8));
        dto.setToken(token);
        
        // Non inviare la password hash
        dto.setPassword(null);
        
        return dto;
    }
}