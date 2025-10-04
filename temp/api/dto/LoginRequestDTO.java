package com.bancaapple.api.dto;

/**
 * DTO per la richiesta di login
 */
public class LoginRequestDTO {
    private String username;
    private String password;
    
    // Costruttori
    public LoginRequestDTO() {
    }
    
    public LoginRequestDTO(String username, String password) {
        this.username = username;
        this.password = password;
    }
    
    // Getters e Setters
    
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
}