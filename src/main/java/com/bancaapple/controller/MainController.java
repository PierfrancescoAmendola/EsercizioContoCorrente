package com.bancaapple.controller;

import com.bancaapple.boundary.AuthenticationService;
import com.bancaapple.boundary.BankingService;
import com.bancaapple.entity.User;
import com.bancaapple.entity.Persona;
import com.bancaapple.entity.ContoCorrente;
import com.bancaapple.exception.AutenticazioneException;
import com.bancaapple.exception.DatabaseException;
import com.bancaapple.exception.VersamentoErratoException;
import com.bancaapple.exception.PrelievoErratoException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Controller principale per coordinare le operazioni del sistema bancario
 * Gestisce l'interazione tra GUI e servizi business
 */
public class MainController {
    
    private final AuthenticationService authService;
    private final BankingService bankingService;
    private User currentUser;
    private Persona currentPersona;
    
    public MainController() {
        this.authService = new AuthenticationService();
        this.bankingService = new BankingService();
    }
    
    // === METODI DI AUTENTICAZIONE ===
    
    /**
     * Effettua il login
     */
    public boolean login(String username, String password) {
        try {
            currentUser = authService.login(username, password);
            
            // Carica i dati della persona associata
            Optional<Persona> personaOpt = bankingService.getPersonaByUserId(currentUser.getId());
            if (personaOpt.isPresent()) {
                currentPersona = personaOpt.get();
                // Carica i conti correnti
                List<ContoCorrente> conti = bankingService.getContiByPersona(currentPersona);
                currentPersona.setElencoConti(conti);
            }
            
            return true;
            
        } catch (AutenticazioneException | DatabaseException e) {
            System.err.println("Errore nel login: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Effettua la registrazione
     */
    public boolean register(String username, String password, String email) {
        try {
            authService.register(username, password, email);
            return true;
            
        } catch (AutenticazioneException e) {
            System.err.println("Errore nella registrazione: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Effettua il logout
     */
    public void logout() {
        authService.logout();
        currentUser = null;
        currentPersona = null;
    }
    
    /**
     * Verifica se l'utente è autenticato
     */
    public boolean isAuthenticated() {
        return authService.isAuthenticated();
    }
    
    // === METODI DI GESTIONE PROFILO ===
    
    /**
     * Completa il profilo creando i dati della persona
     */
    public boolean completaProfile(String nome, String cognome, String codiceFiscale, 
                                  String cap, String indirizzo, String telefono) {
        if (!isAuthenticated()) {
            return false;
        }
        
        try {
            currentPersona = bankingService.createCliente(currentUser, nome, cognome, 
                    codiceFiscale, cap, indirizzo, telefono);
            return true;
            
        } catch (DatabaseException e) {
            System.err.println("Errore nel completamento profilo: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Verifica se il profilo è completo
     */
    public boolean isProfileComplete() {
        return currentPersona != null;
    }
    
    // === METODI DI GESTIONE CONTI ===
    
    /**
     * Crea un nuovo conto corrente
     */
    public boolean createConto(ContoCorrente.TipoConto tipoConto) {
        if (!isProfileComplete()) {
            return false;
        }
        
        try {
            ContoCorrente nuovoConto = bankingService.createContoCorrente(currentPersona, tipoConto);
            
            // Aggiorna la lista dei conti della persona corrente
            List<ContoCorrente> conti = bankingService.getContiByPersona(currentPersona);
            currentPersona.setElencoConti(conti);
            
            System.out.println("✅ Conto creato con successo: " + nuovoConto.getIban());
            return true;
            
        } catch (DatabaseException e) {
            System.err.println("Errore nella creazione del conto: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Effettua un versamento
     */
    public boolean versamento(String iban, double importo) {
        try {
            bankingService.versamento(iban, BigDecimal.valueOf(importo));
            
            // Aggiorna i dati locali
            refreshContiData();
            return true;
            
        } catch (DatabaseException | VersamentoErratoException e) {
            System.err.println("Errore nel versamento: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Effettua un prelievo
     */
    public boolean prelievo(String iban, double importo) {
        try {
            bankingService.prelievo(iban, BigDecimal.valueOf(importo));
            
            // Aggiorna i dati locali
            refreshContiData();
            return true;
            
        } catch (DatabaseException | PrelievoErratoException e) {
            System.err.println("Errore nel prelievo: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Effettua una spesa con carta
     */
    public boolean spesaCarta(String iban, double importo) {
        try {
            bankingService.spesaCarta(iban, BigDecimal.valueOf(importo));
            
            // Aggiorna i dati locali
            refreshContiData();
            return true;
            
        } catch (DatabaseException e) {
            System.err.println("Errore nella spesa con carta: " + e.getMessage());
            return false;
        }
    }
    
    // === METODI DI CONSULTAZIONE ===
    
    /**
     * Ottiene il patrimonio totale dell'utente corrente
     */
    public double getPatrimonioTotale() {
        if (!isProfileComplete()) {
            return 0.0;
        }
        
        try {
            BigDecimal patrimonio = bankingService.getPatrimonioTotale(currentPersona);
            return patrimonio.doubleValue();
            
        } catch (DatabaseException e) {
            System.err.println("Errore nel calcolo del patrimonio: " + e.getMessage());
            return 0.0;
        }
    }
    
    /**
     * Ottiene la lista dei conti dell'utente corrente
     */
    public List<ContoCorrente> getContiCorrente() {
        if (!isProfileComplete()) {
            return List.of();
        }
        
        return currentPersona.getElencoConti();
    }
    
    /**
     * Cerca un conto per IBAN
     */
    public Optional<ContoCorrente> getContoByIban(String iban) {
        try {
            return bankingService.getContoByIban(iban);
        } catch (DatabaseException e) {
            System.err.println("Errore nella ricerca del conto: " + e.getMessage());
            return Optional.empty();
        }
    }
    
    // === METODI DI UTILITÀ ===
    
    /**
     * Aggiorna i dati dei conti correnti dal database
     */
    private void refreshContiData() {
        if (currentPersona != null) {
            try {
                List<ContoCorrente> conti = bankingService.getContiByPersona(currentPersona);
                currentPersona.setElencoConti(conti);
            } catch (DatabaseException e) {
                System.err.println("Errore nell'aggiornamento dei dati: " + e.getMessage());
            }
        }
    }
    
    /**
     * Ottiene l'utente corrente
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Ottiene la persona corrente
     */
    public Persona getCurrentPersona() {
        return currentPersona;
    }
    
    /**
     * Cambia la password dell'utente corrente
     */
    public boolean changePassword(String oldPassword, String newPassword) {
        try {
            authService.changePassword(oldPassword, newPassword);
            return true;
            
        } catch (AutenticazioneException e) {
            System.err.println("Errore nel cambio password: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Ottiene un messaggio di benvenuto personalizzato
     */
    public String getWelcomeMessage() {
        if (currentUser != null) {
            if (currentPersona != null) {
                return "Benvenuto, " + currentPersona.getNomeCompleto() + "! 👋";
            } else {
                return "Benvenuto, " + currentUser.getUsername() + "! 👋";
            }
        }
        return "Benvenuto in Banca Apple! 🍎";
    }
    
    /**
     * Verifica la validità di un IBAN
     */
    public boolean isValidIban(String iban) {
        return iban != null && iban.matches("^IT\\d{2}\\s?[A-Z]\\d{3}\\s?\\d{4}\\s?\\d{4}\\s?\\d{4}\\s?\\d{7}$");
    }
    
    /**
     * Formatta un importo per la visualizzazione
     */
    public String formatCurrency(double amount) {
        return String.format("€ %.2f", amount);
    }
}
