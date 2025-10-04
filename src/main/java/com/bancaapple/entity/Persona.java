package com.bancaapple.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entità Persona (cliente della banca) - refactoring della classe originale
 */
public class Persona {
    private Long id;
    private Long userId;
    private String nome;
    private String cognome;
    private String codiceFiscale;
    private String cap;
    private String indirizzo;
    private String telefono;
    private LocalDate dataNascita;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Lista dei conti correnti associati (caricata dal DAO)
    private List<ContoCorrente> elencoConti;
    
    // Costruttori
    public Persona() {
        this.elencoConti = new ArrayList<>();
    }
    
    public Persona(String nome, String cognome, String codiceFiscale, String cap) {
        this();
        this.nome = nome;
        this.cognome = cognome;
        this.codiceFiscale = codiceFiscale;
        this.cap = cap;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Metodi di business
    public void aggiungiContoCorrente(ContoCorrente conto) {
        if (conto != null && !elencoConti.contains(conto)) {
            elencoConti.add(conto);
        }
    }
    
    public void rimuoviContoCorrente(ContoCorrente conto) {
        elencoConti.remove(conto);
    }
    
    public String getNomeCompleto() {
        return nome + " " + cognome;
    }
    
    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getCognome() { return cognome; }
    public void setCognome(String cognome) { this.cognome = cognome; }
    
    public String getCodiceFiscale() { return codiceFiscale; }
    public void setCodiceFiscale(String codiceFiscale) { this.codiceFiscale = codiceFiscale; }
    
    public String getCap() { return cap; }
    public void setCap(String cap) { this.cap = cap; }
    
    public String getIndirizzo() { return indirizzo; }
    public void setIndirizzo(String indirizzo) { this.indirizzo = indirizzo; }
    
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    
    public LocalDate getDataNascita() { return dataNascita; }
    public void setDataNascita(LocalDate dataNascita) { this.dataNascita = dataNascita; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public List<ContoCorrente> getElencoConti() { return elencoConti; }
    public void setElencoConti(List<ContoCorrente> elencoConti) { 
        this.elencoConti = elencoConti != null ? elencoConti : new ArrayList<>(); 
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("👤 Intestatario: ").append(getNomeCompleto())
          .append("\n📧 Codice Fiscale: ").append(codiceFiscale)
          .append("\n🏠 CAP: ").append(cap);
        
        if (indirizzo != null) {
            sb.append("\n📍 Indirizzo: ").append(indirizzo);
        }
        
        if (telefono != null) {
            sb.append("\n📱 Telefono: ").append(telefono);
        }
        
        sb.append("\n\n💳 Conti Correnti (").append(elencoConti.size()).append("):");
        for (ContoCorrente conto : elencoConti) {
            if (conto != null) {
                sb.append("\n  ").append(conto.toString());
            }
        }
        
        return sb.toString();
    }
}
