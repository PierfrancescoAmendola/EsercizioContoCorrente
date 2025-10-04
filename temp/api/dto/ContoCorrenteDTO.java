package com.bancaapple.api.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object per il ContoCorrente
 */
public class ContoCorrenteDTO {
    
    private Long id;
    private String numeroConto;
    private Double saldo;
    private String tipoConto;
    private LocalDateTime dataCreazione;
    private String intestatario;
    private Long idPersona;
    private boolean cartaAbilitata;
    
    // Costruttore vuoto richiesto per la serializzazione/deserializzazione JSON
    public ContoCorrenteDTO() {
    }
    
    // Getters e Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNumeroConto() {
        return numeroConto;
    }
    
    public void setNumeroConto(String numeroConto) {
        this.numeroConto = numeroConto;
    }
    
    public Double getSaldo() {
        return saldo;
    }
    
    public void setSaldo(Double saldo) {
        this.saldo = saldo;
    }
    
    public String getTipoConto() {
        return tipoConto;
    }
    
    public void setTipoConto(String tipoConto) {
        this.tipoConto = tipoConto;
    }
    
    public LocalDateTime getDataCreazione() {
        return dataCreazione;
    }
    
    public void setDataCreazione(LocalDateTime dataCreazione) {
        this.dataCreazione = dataCreazione;
    }
    
    public String getIntestatario() {
        return intestatario;
    }
    
    public void setIntestatario(String intestatario) {
        this.intestatario = intestatario;
    }
    
    public Long getIdPersona() {
        return idPersona;
    }
    
    public void setIdPersona(Long idPersona) {
        this.idPersona = idPersona;
    }
    
    public boolean isCartaAbilitata() {
        return cartaAbilitata;
    }
    
    public void setCartaAbilitata(boolean cartaAbilitata) {
        this.cartaAbilitata = cartaAbilitata;
    }
}