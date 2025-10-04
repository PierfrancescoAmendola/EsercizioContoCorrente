package com.bancaapple.api.dto;

/**
 * DTO per le informazioni utente
 */
public class UserDTO {
    private Long id;
    private String username;
    private String password;
    private String email;
    private Long idPersona;
    private String token;
    
    // Costruttore vuoto richiesto per la serializzazione/deserializzazione JSON
    public UserDTO() {
    }
    
    // Getters e Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public Long getIdPersona() {
        return idPersona;
    }
    
    public void setIdPersona(Long idPersona) {
        this.idPersona = idPersona;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
}