package com.bancaapple.api.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bancaapple.api.dto.LoginRequestDTO;
import com.bancaapple.api.dto.UserDTO;
import com.bancaapple.api.service.ApiAuthService;

/**
 * Controller REST per la gestione dell'autenticazione
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private ApiAuthService authService;
    
    /**
     * Endpoint per il login
     * @param request credenziali di accesso
     * @return informazioni utente e token di autenticazione
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request) {
        try {
            UserDTO userDTO = authService.login(request.getUsername(), request.getPassword());
            return ResponseEntity.ok(userDTO);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Credenziali non valide: " + e.getMessage());
        }
    }
    
    /**
     * Endpoint per la registrazione
     * @param user dati utente da registrare
     * @return informazioni utente registrato
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UserDTO user) {
        try {
            UserDTO userDTO = authService.register(user);
            return ResponseEntity.ok(userDTO);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Errore nella registrazione: " + e.getMessage());
        }
    }
    
    /**
     * Verifica lo stato di autenticazione attuale
     * @return stato di autenticazione
     */
    @GetMapping("/status")
    public ResponseEntity<String> getStatus() {
        return ResponseEntity.ok("API Auth Service is running");
    }
}