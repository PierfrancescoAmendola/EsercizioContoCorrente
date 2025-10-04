package com.bancaapple.entity;

import com.bancaapple.exception.VersamentoErratoException;
import com.bancaapple.exception.PrelievoErratoException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entità ContoCorrente - refactoring della classe originale con miglioramenti
 */
public class ContoCorrente {
    
    // Costanti per limiti operazioni
    public static final BigDecimal VERSAMENTO_MIN = BigDecimal.ZERO;
    public static final BigDecimal VERSAMENTO_MAX = BigDecimal.valueOf(1000);
    public static final BigDecimal PRELIEVO_MIN = BigDecimal.ZERO;
    public static final BigDecimal PRELIEVO_MAX = BigDecimal.valueOf(250);
    
    // Attributi
    private Long id;
    private String iban;
    private Long personaId;
    private BigDecimal saldo;
    private TipoConto tipoConto;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Relazioni
    private Persona intestatario;
    private List<Transazione> transazioni;
    
    // Enumerazione per tipo conto
    public enum TipoConto {
        STANDARD, CON_CARTA
    }
    
    // Costruttori
    public ContoCorrente() {
        this.saldo = BigDecimal.ZERO;
        this.tipoConto = TipoConto.STANDARD;
        this.isActive = true;
        this.transazioni = new ArrayList<>();
    }
    
    public ContoCorrente(String iban, Persona intestatario) {
        this();
        this.iban = iban;
        this.intestatario = intestatario;
        if (intestatario != null) {
            this.personaId = intestatario.getId();
            intestatario.aggiungiContoCorrente(this);
        }
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Metodi di business
    
    /**
     * Effettua un versamento sul conto
     * @param importo L'importo da versare
     * @throws VersamentoErratoException Se l'importo non è valido
     */
    public void versa(BigDecimal importo) throws VersamentoErratoException {
        if (importo == null) {
            throw new VersamentoErratoException("Importo non può essere null");
        }
        
        if (importo.compareTo(VERSAMENTO_MIN) < 0 || importo.compareTo(VERSAMENTO_MAX) > 0) {
            throw new VersamentoErratoException(
                String.format("Importo non valido. Min: €%.2f, Max: €%.2f", 
                    VERSAMENTO_MIN.doubleValue(), VERSAMENTO_MAX.doubleValue())
            );
        }
        
        this.saldo = this.saldo.add(importo);
        this.updatedAt = LocalDateTime.now();
        
        System.out.printf("✅ Versamento completato: €%.2f sul conto %s. Nuovo saldo: €%.2f%n", 
                importo.doubleValue(), iban, saldo.doubleValue());
    }
    
    /**
     * Effettua un prelievo dal conto
     * @param importo L'importo da prelevare
     * @return true se il prelievo è andato a buon fine
     * @throws PrelievoErratoException Se il prelievo non è possibile
     */
    public boolean preleva(BigDecimal importo) throws PrelievoErratoException {
        if (importo == null) {
            throw new PrelievoErratoException("Importo non può essere null");
        }
        
        if (importo.compareTo(PRELIEVO_MIN) < 0 || importo.compareTo(PRELIEVO_MAX) > 0) {
            throw new PrelievoErratoException(
                String.format("Importo non valido. Min: €%.2f, Max: €%.2f", 
                    PRELIEVO_MIN.doubleValue(), PRELIEVO_MAX.doubleValue())
            );
        }
        
        if (importo.compareTo(saldo) > 0) {
            throw new PrelievoErratoException(
                String.format("Saldo insufficiente. Saldo disponibile: €%.2f", saldo.doubleValue())
            );
        }
        
        this.saldo = this.saldo.subtract(importo);
        this.updatedAt = LocalDateTime.now();
        
        System.out.printf("✅ Prelievo completato: €%.2f dal conto %s. Nuovo saldo: €%.2f%n", 
                importo.doubleValue(), iban, saldo.doubleValue());
        
        return true;
    }
    
    /**
     * Verifica se il conto può effettuare un prelievo
     */
    public boolean puoPrelevare(BigDecimal importo) {
        return importo != null && 
               importo.compareTo(PRELIEVO_MIN) >= 0 && 
               importo.compareTo(PRELIEVO_MAX) <= 0 &&
               importo.compareTo(saldo) <= 0;
    }
    
    /**
     * Verifica se il conto può effettuare un versamento
     */
    public boolean puoVersare(BigDecimal importo) {
        return importo != null && 
               importo.compareTo(VERSAMENTO_MIN) >= 0 && 
               importo.compareTo(VERSAMENTO_MAX) <= 0;
    }
    
    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getIban() { return iban; }
    public void setIban(String iban) { this.iban = iban; }
    
    public Long getPersonaId() { return personaId; }
    public void setPersonaId(Long personaId) { this.personaId = personaId; }
    
    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
    
    public TipoConto getTipoConto() { return tipoConto; }
    public void setTipoConto(TipoConto tipoConto) { this.tipoConto = tipoConto; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public Persona getIntestatario() { return intestatario; }
    public void setIntestatario(Persona intestatario) { 
        this.intestatario = intestatario;
        if (intestatario != null) {
            this.personaId = intestatario.getId();
        }
    }
    
    public List<Transazione> getTransazioni() { return transazioni; }
    public void setTransazioni(List<Transazione> transazioni) { 
        this.transazioni = transazioni != null ? transazioni : new ArrayList<>(); 
    }
    
    @Override
    public String toString() {
        String intestatarioNome = intestatario != null ? intestatario.getNomeCompleto() : "N/A";
        return String.format("💳 IBAN: %s | 💰 Saldo: €%.2f | 👤 %s | 🏷️ %s", 
                iban, saldo.doubleValue(), intestatarioNome, tipoConto);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ContoCorrente that = (ContoCorrente) obj;
        return iban != null ? iban.equals(that.iban) : that.iban == null;
    }
    
    @Override
    public int hashCode() {
        return iban != null ? iban.hashCode() : 0;
    }
}
