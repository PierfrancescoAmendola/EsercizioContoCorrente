package com.bancaapple.boundary;

import com.bancaapple.dao.PersonaDAO;
import com.bancaapple.dao.ContoCorrenteDAO;
import com.bancaapple.dao.impl.PersonaDAOImpl;
import com.bancaapple.dao.impl.ContoCorrenteDAOImpl;
import com.bancaapple.entity.Persona;
import com.bancaapple.entity.ContoCorrente;
import com.bancaapple.entity.ContoCorrenteConCarta;
import com.bancaapple.entity.User;
import com.bancaapple.exception.DatabaseException;
import com.bancaapple.exception.VersamentoErratoException;
import com.bancaapple.exception.PrelievoErratoException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Servizio principale per operazioni bancarie
 * Boundary Pattern per gestire la logica di business
 */
public class BankingService {
    
    private final PersonaDAO personaDAO;
    private final ContoCorrenteDAO contoDAO;
    private final Random random;
    
    public BankingService() {
        this.personaDAO = new PersonaDAOImpl();
        this.contoDAO = new ContoCorrenteDAOImpl();
        this.random = new Random();
    }
    
    /**
     * Crea un nuovo cliente (Persona) associato a un utente
     */
    public Persona createCliente(User user, String nome, String cognome, String codiceFiscale, 
                                String cap, String indirizzo, String telefono) throws DatabaseException {
        
        // Verifica se esiste già una persona per questo utente
        Optional<Persona> existingPersona = personaDAO.findByUserId(user.getId());
        if (existingPersona.isPresent()) {
            throw new DatabaseException("Esiste già un cliente associato a questo utente");
        }
        
        // Verifica se il codice fiscale è già in uso
        if (personaDAO.existsByCodiceFiscale(codiceFiscale)) {
            throw new DatabaseException("Codice fiscale già registrato");
        }
        
        // Crea nuova persona
        Persona persona = new Persona(nome, cognome, codiceFiscale, cap);
        persona.setUserId(user.getId());
        persona.setIndirizzo(indirizzo);
        persona.setTelefono(telefono);
        
        return personaDAO.save(persona);
    }
    
    /**
     * Crea un nuovo conto corrente per una persona
     */
    public ContoCorrente createContoCorrente(Persona persona, ContoCorrente.TipoConto tipoConto) throws DatabaseException {
        String iban = generateIban();
        
        ContoCorrente conto;
        if (tipoConto == ContoCorrente.TipoConto.CON_CARTA) {
            String numeroCarta = generateNumeroCarta();
            conto = new ContoCorrenteConCarta(iban, persona, numeroCarta);
        } else {
            conto = new ContoCorrente(iban, persona);
        }
        
        conto.setTipoConto(tipoConto);
        return contoDAO.save(conto);
    }
    
    /**
     * Effettua un versamento su un conto corrente
     */
    public void versamento(String iban, BigDecimal importo) throws DatabaseException, VersamentoErratoException {
        Optional<ContoCorrente> contoOpt = contoDAO.findByIban(iban);
        
        if (contoOpt.isEmpty()) {
            throw new DatabaseException("Conto corrente non trovato");
        }
        
        ContoCorrente conto = contoOpt.get();
        
        if (!conto.isActive()) {
            throw new DatabaseException("Conto corrente non attivo");
        }
        
        // Effettua il versamento
        conto.versa(importo);
        
        // Aggiorna nel database
        contoDAO.updateSaldo(conto.getId(), conto.getSaldo());
        
        System.out.printf("💰 Versamento di €%.2f completato su conto %s%n", 
                importo.doubleValue(), iban);
    }
    
    /**
     * Effettua un prelievo da un conto corrente
     */
    public void prelievo(String iban, BigDecimal importo) throws DatabaseException, PrelievoErratoException {
        Optional<ContoCorrente> contoOpt = contoDAO.findByIban(iban);
        
        if (contoOpt.isEmpty()) {
            throw new DatabaseException("Conto corrente non trovato");
        }
        
        ContoCorrente conto = contoOpt.get();
        
        if (!conto.isActive()) {
            throw new DatabaseException("Conto corrente non attivo");
        }
        
        // Effettua il prelievo
        conto.preleva(importo);
        
        // Aggiorna nel database
        contoDAO.updateSaldo(conto.getId(), conto.getSaldo());
        
        System.out.printf("💸 Prelievo di €%.2f completato da conto %s%n", 
                importo.doubleValue(), iban);
    }
    
    /**
     * Effettua una spesa con carta (solo per ContoCorrenteConCarta)
     */
    public void spesaCarta(String iban, BigDecimal importo) throws DatabaseException {
        Optional<ContoCorrente> contoOpt = contoDAO.findByIban(iban);
        
        if (contoOpt.isEmpty()) {
            throw new DatabaseException("Conto corrente non trovato");
        }
        
        ContoCorrente conto = contoOpt.get();
        
        if (!(conto instanceof ContoCorrenteConCarta)) {
            throw new DatabaseException("Questo conto non ha una carta associata");
        }
        
        ContoCorrenteConCarta contoConCarta = (ContoCorrenteConCarta) conto;
        
        if (!contoConCarta.isActive()) {
            throw new DatabaseException("Conto corrente non attivo");
        }
        
        if (!contoConCarta.isCartaAttiva()) {
            throw new DatabaseException("Carta non attiva");
        }
        
        // Effettua la spesa
        boolean success = contoConCarta.aggiungiSpesa(importo);
        
        if (!success) {
            throw new DatabaseException("Spesa non autorizzata");
        }
        
        // Aggiorna nel database (dovremmo aggiornare anche il saldo mensile della carta)
        contoDAO.update(contoConCarta);
        
        System.out.printf("💳 Spesa di €%.2f completata con carta su conto %s%n", 
                importo.doubleValue(), iban);
    }
    
    /**
     * Ottiene tutti i conti di una persona
     */
    public List<ContoCorrente> getContiByPersona(Persona persona) throws DatabaseException {
        return contoDAO.findByPersonaId(persona.getId());
    }
    
    /**
     * Ottiene una persona per user ID
     */
    public Optional<Persona> getPersonaByUserId(Long userId) throws DatabaseException {
        return personaDAO.findByUserId(userId);
    }
    
    /**
     * Ottiene un conto corrente per IBAN
     */
    public Optional<ContoCorrente> getContoByIban(String iban) throws DatabaseException {
        return contoDAO.findByIban(iban);
    }
    
    /**
     * Calcola il patrimonio totale di una persona
     */
    public BigDecimal getPatrimonioTotale(Persona persona) throws DatabaseException {
        return contoDAO.calculateTotalSaldoByPersona(persona.getId());
    }
    
    /**
     * Disattiva un conto corrente
     */
    public void disattivaConto(String iban) throws DatabaseException {
        Optional<ContoCorrente> contoOpt = contoDAO.findByIban(iban);
        
        if (contoOpt.isEmpty()) {
            throw new DatabaseException("Conto corrente non trovato");
        }
        
        ContoCorrente conto = contoOpt.get();
        contoDAO.deactivateAccount(conto.getId());
        
        System.out.println("🔒 Conto " + iban + " disattivato");
    }
    
    /**
     * Attiva un conto corrente
     */
    public void attivaConto(String iban) throws DatabaseException {
        Optional<ContoCorrente> contoOpt = contoDAO.findByIban(iban);
        
        if (contoOpt.isEmpty()) {
            throw new DatabaseException("Conto corrente non trovato");
        }
        
        ContoCorrente conto = contoOpt.get();
        contoDAO.activateAccount(conto.getId());
        
        System.out.println("🔓 Conto " + iban + " attivato");
    }
    
    /**
     * Genera un IBAN italiano casuale
     */
    private String generateIban() {
        StringBuilder iban = new StringBuilder("IT60 X054 2811 1010 0000 0");
        
        // Genera 6 cifre casuali per completare l'IBAN
        for (int i = 0; i < 6; i++) {
            iban.append(random.nextInt(10));
        }
        
        return iban.toString();
    }
    
    /**
     * Genera un numero di carta casuale
     */
    private String generateNumeroCarta() {
        StringBuilder carta = new StringBuilder();
        
        // Genera 16 cifre casuali
        for (int i = 0; i < 16; i++) {
            if (i > 0 && i % 4 == 0) {
                carta.append(" ");
            }
            carta.append(random.nextInt(10));
        }
        
        return carta.toString();
    }
    
    /**
     * Cerca clienti per nome
     */
    public List<Persona> searchClienti(String searchTerm) throws DatabaseException {
        return personaDAO.searchByName(searchTerm);
    }
    
    /**
     * Ottiene tutti i conti attivi
     */
    public List<ContoCorrente> getAllContiAttivi() throws DatabaseException {
        return contoDAO.findAllActive();
    }
}
