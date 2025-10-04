package com.bancaapple.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entità Transazione per tracciare tutte le operazioni sui conti
 */
public class Transazione {
    
    public enum TipoTransazione {
        VERSAMENTO, PRELIEVO, BONIFICO, SPESA_CARTA
    }
    
    public enum StatoTransazione {
        COMPLETATA, FALLITA, IN_ATTESA
    }
    
    // Attributi
    private Long id;
    private Long contoId;
    private TipoTransazione tipoTransazione;
    private BigDecimal importo;
    private String descrizione;
    private LocalDateTime dataTransazione;
    private String contoDestinatario; // Per bonifici
    private StatoTransazione stato;
    
    // Relazioni
    private ContoCorrente conto;
    
    // Costruttori
    public Transazione() {
        this.dataTransazione = LocalDateTime.now();
        this.stato = StatoTransazione.COMPLETATA;
    }
    
    public Transazione(Long contoId, TipoTransazione tipo, BigDecimal importo, String descrizione) {
        this();
        this.contoId = contoId;
        this.tipoTransazione = tipo;
        this.importo = importo;
        this.descrizione = descrizione;
    }
    
    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getContoId() { return contoId; }
    public void setContoId(Long contoId) { this.contoId = contoId; }
    
    public TipoTransazione getTipoTransazione() { return tipoTransazione; }
    public void setTipoTransazione(TipoTransazione tipoTransazione) { this.tipoTransazione = tipoTransazione; }
    
    public BigDecimal getImporto() { return importo; }
    public void setImporto(BigDecimal importo) { this.importo = importo; }
    
    public String getDescrizione() { return descrizione; }
    public void setDescrizione(String descrizione) { this.descrizione = descrizione; }
    
    public LocalDateTime getDataTransazione() { return dataTransazione; }
    public void setDataTransazione(LocalDateTime dataTransazione) { this.dataTransazione = dataTransazione; }
    
    public String getContoDestinatario() { return contoDestinatario; }
    public void setContoDestinatario(String contoDestinatario) { this.contoDestinatario = contoDestinatario; }
    
    public StatoTransazione getStato() { return stato; }
    public void setStato(StatoTransazione stato) { this.stato = stato; }
    
    public ContoCorrente getConto() { return conto; }
    public void setConto(ContoCorrente conto) { 
        this.conto = conto;
        if (conto != null) {
            this.contoId = conto.getId();
        }
    }
    
    @Override
    public String toString() {
        String emoji = getEmojiByTipo();
        return String.format("%s %s: €%.2f - %s [%s]", 
                emoji, 
                tipoTransazione, 
                importo.doubleValue(), 
                descrizione != null ? descrizione : "N/A",
                stato);
    }
    
    /**
     * Metodo per ottenere l'emoji associato al tipo di transazione
     * @return L'emoji corrispondente al tipo di transazione
     */
    public String getEmojiByTipo() {
        return switch (tipoTransazione) {
            case VERSAMENTO -> "⬆️";
            case PRELIEVO -> "⬇️";
            case BONIFICO -> "💸";
            case SPESA_CARTA -> "💳";
            default -> "📝";
        };
    }
}
