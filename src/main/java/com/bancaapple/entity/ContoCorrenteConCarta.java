package com.bancaapple.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entità ContoCorrenteConCarta - estende ContoCorrente con funzionalità carta
 */
public class ContoCorrenteConCarta extends ContoCorrente {
    
    // Attributi specifici per la carta
    private Long cartaId;
    private String numeroCarta;
    private BigDecimal saldoMensile;
    private BigDecimal limiteMensile;
    private String pinHash;
    private LocalDate dataScadenza;
    private boolean cartaAttiva;
    
    // Costruttori
    public ContoCorrenteConCarta() {
        super();
        setTipoConto(TipoConto.CON_CARTA);
        this.saldoMensile = BigDecimal.valueOf(1500.00);
        this.limiteMensile = BigDecimal.valueOf(1500.00);
        this.cartaAttiva = true;
    }
    
    public ContoCorrenteConCarta(String iban, Persona intestatario, String numeroCarta) {
        super(iban, intestatario);
        setTipoConto(TipoConto.CON_CARTA);
        this.numeroCarta = numeroCarta;
        this.saldoMensile = BigDecimal.valueOf(1500.00);
        this.limiteMensile = BigDecimal.valueOf(1500.00);
        this.cartaAttiva = true;
        
        // Imposta scadenza a 5 anni da oggi
        this.dataScadenza = LocalDate.now().plusYears(5);
    }
    
    // Metodi specifici per la carta
    
    /**
     * Aggiunge una spesa al saldo mensile della carta
     * @param spesa L'importo della spesa
     * @return true se la spesa è stata registrata con successo
     */
    public boolean aggiungiSpesa(BigDecimal spesa) {
        if (spesa == null || spesa.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        if (!cartaAttiva) {
            System.out.println("❌ Carta non attiva");
            return false;
        }
        
        if (spesa.compareTo(saldoMensile) > 0) {
            System.out.printf("❌ Spesa rifiutata: €%.2f. Saldo mensile disponibile: €%.2f%n", 
                    spesa.doubleValue(), saldoMensile.doubleValue());
            return false;
        }
        
        this.saldoMensile = this.saldoMensile.subtract(spesa);
        setUpdatedAt(LocalDateTime.now());
        
        System.out.printf("✅ Spesa registrata: €%.2f. Saldo mensile rimanente: €%.2f%n", 
                spesa.doubleValue(), saldoMensile.doubleValue());
        
        return true;
    }
    
    /**
     * Ripristina il saldo mensile della carta
     */
    public void ripristinaSaldoMensile() {
        this.saldoMensile = this.limiteMensile;
        setUpdatedAt(LocalDateTime.now());
        System.out.printf("🔄 Saldo mensile ripristinato a €%.2f%n", limiteMensile.doubleValue());
    }
    
    /**
     * Verifica se la carta è scaduta
     */
    public boolean isCartaScaduta() {
        return dataScadenza != null && dataScadenza.isBefore(LocalDate.now());
    }
    
    /**
     * Verifica se la carta può effettuare una spesa
     */
    public boolean puoSpendere(BigDecimal importo) {
        return cartaAttiva && 
               !isCartaScaduta() && 
               importo != null && 
               importo.compareTo(BigDecimal.ZERO) > 0 && 
               importo.compareTo(saldoMensile) <= 0;
    }
    
    /**
     * Blocca la carta
     */
    public void bloccaCarta() {
        this.cartaAttiva = false;
        setUpdatedAt(LocalDateTime.now());
        System.out.println("🔒 Carta bloccata");
    }
    
    /**
     * Sblocca la carta
     */
    public void sbloccaCarta() {
        this.cartaAttiva = true;
        setUpdatedAt(LocalDateTime.now());
        System.out.println("🔓 Carta sbloccata");
    }
    
    // Getters e Setters
    public Long getCartaId() { return cartaId; }
    public void setCartaId(Long cartaId) { this.cartaId = cartaId; }
    
    public String getNumeroCarta() { return numeroCarta; }
    public void setNumeroCarta(String numeroCarta) { this.numeroCarta = numeroCarta; }
    
    public BigDecimal getSaldoMensile() { return saldoMensile; }
    public void setSaldoMensile(BigDecimal saldoMensile) { this.saldoMensile = saldoMensile; }
    
    public BigDecimal getLimiteMensile() { return limiteMensile; }
    public void setLimiteMensile(BigDecimal limiteMensile) { this.limiteMensile = limiteMensile; }
    
    public String getPinHash() { return pinHash; }
    public void setPinHash(String pinHash) { this.pinHash = pinHash; }
    
    public LocalDate getDataScadenza() { return dataScadenza; }
    public void setDataScadenza(LocalDate dataScadenza) { this.dataScadenza = dataScadenza; }
    
    public boolean isCartaAttiva() { return cartaAttiva; }
    public void setCartaAttiva(boolean cartaAttiva) { this.cartaAttiva = cartaAttiva; }
    
    /**
     * Formatta il numero della carta per la visualizzazione (nasconde parte del numero)
     */
    public String getNumeroCartaMascherato() {
        if (numeroCarta == null || numeroCarta.length() < 4) {
            return "****";
        }
        
        String ultimeQuattro = numeroCarta.substring(numeroCarta.length() - 4);
        return "**** **** **** " + ultimeQuattro;
    }
    
    @Override
    public String toString() {
        String baseInfo = super.toString();
        String statoScadenza = isCartaScaduta() ? " (SCADUTA)" : "";
        String statoCarta = cartaAttiva ? "ATTIVA" : "BLOCCATA";
        
        return String.format("%s | 💳 Carta: %s | 🛡️ %s%s | 💰 Saldo mensile: €%.2f/€%.2f", 
                baseInfo, 
                getNumeroCartaMascherato(), 
                statoCarta, 
                statoScadenza,
                saldoMensile.doubleValue(), 
                limiteMensile.doubleValue());
    }
}
