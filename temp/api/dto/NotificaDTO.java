package com.bancaapple.api.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object per le Notifiche
 */
public class NotificaDTO {
    
    private Long id;
    private String titolo;
    private String messaggio;
    private LocalDateTime dataCreazione;
    private Boolean letta;
    private String tipo;
    private Long idPersona;
    private Long idRiferimento;
    
    // Costruttore vuoto richiesto per la serializzazione/deserializzazione JSON
    public NotificaDTO() {
    }
    
    // Getters e Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitolo() {
        return titolo;
    }
    
    public void setTitolo(String titolo) {
        this.titolo = titolo;
    }
    
    public String getMessaggio() {
        return messaggio;
    }
    
    public void setMessaggio(String messaggio) {
        this.messaggio = messaggio;
    }
    
    public LocalDateTime getDataCreazione() {
        return dataCreazione;
    }
    
    public void setDataCreazione(LocalDateTime dataCreazione) {
        this.dataCreazione = dataCreazione;
    }
    
    public Boolean getLetta() {
        return letta;
    }
    
    public void setLetta(Boolean letta) {
        this.letta = letta;
    }
    
    public String getTipo() {
        return tipo;
    }
    
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    
    public Long getIdPersona() {
        return idPersona;
    }
    
    public void setIdPersona(Long idPersona) {
        this.idPersona = idPersona;
    }
    
    public Long getIdRiferimento() {
        return idRiferimento;
    }
    
    public void setIdRiferimento(Long idRiferimento) {
        this.idRiferimento = idRiferimento;
    }
}