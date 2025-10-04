package com.bancaapple.api.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object per le Transazioni
 */
public class TransazioneDTO {
    
    private Long id;
    private Double importo;
    private LocalDateTime data;
    private String tipo;
    private String descrizione;
    private String stato;
    private Long idConto;
    private String numeroConto;
    private Long idContoRiferimento;
    private String numeroContoRiferimento;
    
    // Costruttore vuoto richiesto per la serializzazione/deserializzazione JSON
    public TransazioneDTO() {
    }
    
    // Getters e Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Double getImporto() {
        return importo;
    }
    
    public void setImporto(Double importo) {
        this.importo = importo;
    }
    
    public LocalDateTime getData() {
        return data;
    }
    
    public void setData(LocalDateTime data) {
        this.data = data;
    }
    
    public String getTipo() {
        return tipo;
    }
    
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    
    public String getDescrizione() {
        return descrizione;
    }
    
    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }
    
    public String getStato() {
        return stato;
    }
    
    public void setStato(String stato) {
        this.stato = stato;
    }
    
    public Long getIdConto() {
        return idConto;
    }
    
    public void setIdConto(Long idConto) {
        this.idConto = idConto;
    }
    
    public String getNumeroConto() {
        return numeroConto;
    }
    
    public void setNumeroConto(String numeroConto) {
        this.numeroConto = numeroConto;
    }
    
    public Long getIdContoRiferimento() {
        return idContoRiferimento;
    }
    
    public void setIdContoRiferimento(Long idContoRiferimento) {
        this.idContoRiferimento = idContoRiferimento;
    }
    
    public String getNumeroContoRiferimento() {
        return numeroContoRiferimento;
    }
    
    public void setNumeroContoRiferimento(String numeroContoRiferimento) {
        this.numeroContoRiferimento = numeroContoRiferimento;
    }
}