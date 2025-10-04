package com.bancaapple.entity;

import java.time.LocalDateTime;

/**
 * Entità per le notifiche utente
 */
public class Notifica {
    
    public enum TipoNotifica {
        INFO, SUCCESS, WARNING, ERROR
    }
    
    private Long id;
    private Long userId;
    private String titolo;
    private String messaggio;
    private TipoNotifica tipo;
    private LocalDateTime dataCreazione;
    private boolean letta;
    private String actionLink; // Optional - può contenere un link a una pagina dell'app
    
    // Costruttori
    public Notifica() {
        this.dataCreazione = LocalDateTime.now();
        this.letta = false;
        this.tipo = TipoNotifica.INFO;
    }
    
    public Notifica(Long userId, String titolo, String messaggio) {
        this();
        this.userId = userId;
        this.titolo = titolo;
        this.messaggio = messaggio;
    }
    
    public Notifica(Long userId, String titolo, String messaggio, TipoNotifica tipo) {
        this(userId, titolo, messaggio);
        this.tipo = tipo;
    }
    
    // Getters e Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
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
    
    public TipoNotifica getTipo() {
        return tipo;
    }
    
    public void setTipo(TipoNotifica tipo) {
        this.tipo = tipo;
    }
    
    public LocalDateTime getDataCreazione() {
        return dataCreazione;
    }
    
    public void setDataCreazione(LocalDateTime dataCreazione) {
        this.dataCreazione = dataCreazione;
    }
    
    public boolean isLetta() {
        return letta;
    }
    
    public void setLetta(boolean letta) {
        this.letta = letta;
    }
    
    public String getActionLink() {
        return actionLink;
    }
    
    public void setActionLink(String actionLink) {
        this.actionLink = actionLink;
    }
    
    /**
     * Ottiene l'icona corrispondente al tipo di notifica
     * @return Emoji rappresentativa
     */
    public String getIcona() {
        return switch (tipo) {
            case INFO -> "ℹ️";
            case SUCCESS -> "✅";
            case WARNING -> "⚠️";
            case ERROR -> "❌";
        };
    }
    
    @Override
    public String toString() {
        return String.format("%s %s: %s", getIcona(), titolo, messaggio);
    }
}