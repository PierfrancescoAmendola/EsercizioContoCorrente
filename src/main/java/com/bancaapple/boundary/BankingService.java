package com.bancaapple.boundary;

import com.bancaapple.dao.PersonaDAO;
import com.bancaapple.dao.ContoCorrenteDAO;
import com.bancaapple.dao.TransazioneDAO;
import com.bancaapple.dao.impl.PersonaDAOImpl;
import com.bancaapple.dao.impl.ContoCorrenteDAOImpl;
import com.bancaapple.dao.impl.TransazioneDAOImpl;
import com.bancaapple.entity.Persona;
import com.bancaapple.entity.ContoCorrente;
import com.bancaapple.entity.ContoCorrenteConCarta;
import com.bancaapple.entity.Transazione;
import com.bancaapple.entity.User;
import com.bancaapple.exception.DatabaseException;
import com.bancaapple.exception.VersamentoErratoException;
import com.bancaapple.exception.PrelievoErratoException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
    private final TransazioneDAO transazioneDAO;
    private final Random random;
    
    public BankingService() {
        this.personaDAO = new PersonaDAOImpl();
        this.contoDAO = new ContoCorrenteDAOImpl();
        this.transazioneDAO = new TransazioneDAOImpl();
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
    public Transazione versamento(String iban, BigDecimal importo, String descrizione) 
            throws DatabaseException, VersamentoErratoException {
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
        
        // Registra la transazione
        Transazione transazione = new Transazione(conto.getId(), Transazione.TipoTransazione.VERSAMENTO, importo, descrizione);
        Transazione savedTransazione = transazioneDAO.save(transazione);
        
        System.out.printf("💰 Versamento di €%.2f completato su conto %s%n", 
                importo.doubleValue(), iban);
                
        return savedTransazione;
    }
    
    /**
     * Metodo di compatibilità per il vecchio versamento
     */
    public void versamento(String iban, BigDecimal importo) throws DatabaseException, VersamentoErratoException {
        versamento(iban, importo, "Versamento");
    }
    
    /**
     * Effettua un prelievo da un conto corrente
     */
    public Transazione prelievo(String iban, BigDecimal importo, String descrizione) 
            throws DatabaseException, PrelievoErratoException {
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
        
        // Registra la transazione
        Transazione transazione = new Transazione(conto.getId(), Transazione.TipoTransazione.PRELIEVO, importo, descrizione);
        Transazione savedTransazione = transazioneDAO.save(transazione);
        
        System.out.printf("💸 Prelievo di €%.2f completato da conto %s%n", 
                importo.doubleValue(), iban);
                
        return savedTransazione;
    }
    
    /**
     * Metodo di compatibilità per il vecchio prelievo
     */
    public void prelievo(String iban, BigDecimal importo) throws DatabaseException, PrelievoErratoException {
        prelievo(iban, importo, "Prelievo");
    }
    
    /**
     * Effettua una spesa con carta (solo per ContoCorrenteConCarta)
     */
    public Transazione spesaCarta(String iban, BigDecimal importo, String descrizione) throws DatabaseException {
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
        
        // Registra la transazione
        Transazione transazione = new Transazione(conto.getId(), Transazione.TipoTransazione.SPESA_CARTA, importo, descrizione);
        Transazione savedTransazione = transazioneDAO.save(transazione);
        
        System.out.printf("💳 Spesa di €%.2f completata con carta su conto %s%n", 
                importo.doubleValue(), iban);
                
        return savedTransazione;
    }
    
    /**
     * Metodo di compatibilità per la vecchia spesa con carta
     */
    public void spesaCarta(String iban, BigDecimal importo) throws DatabaseException {
        spesaCarta(iban, importo, "Spesa con carta");
    }
    
    /**
     * Effettua un bonifico tra due conti
     */
    public Transazione bonifico(String ibanMittente, String ibanDestinatario, BigDecimal importo, String descrizione) 
            throws DatabaseException, PrelievoErratoException, VersamentoErratoException {
        // Verifica esistenza conto mittente
        Optional<ContoCorrente> contoMittenteOpt = contoDAO.findByIban(ibanMittente);
        if (contoMittenteOpt.isEmpty()) {
            throw new DatabaseException("Conto mittente non trovato");
        }
        ContoCorrente contoMittente = contoMittenteOpt.get();
        
        // Verifica esistenza conto destinatario
        Optional<ContoCorrente> contoDestinatarioOpt = contoDAO.findByIban(ibanDestinatario);
        if (contoDestinatarioOpt.isEmpty()) {
            throw new DatabaseException("Conto destinatario non trovato");
        }
        ContoCorrente contoDestinatario = contoDestinatarioOpt.get();
        
        // Verifica che entrambi i conti siano attivi
        if (!contoMittente.isActive() || !contoDestinatario.isActive()) {
            throw new DatabaseException("Uno o entrambi i conti non sono attivi");
        }
        
        // Verifica che l'importo sia positivo
        if (importo.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DatabaseException("L'importo del bonifico deve essere positivo");
        }
        
        // Verifica che il mittente abbia fondi sufficienti
        if (contoMittente.getSaldo().compareTo(importo) < 0) {
            throw new PrelievoErratoException("Saldo insufficiente per effettuare il bonifico");
        }
        
        // Esegui il bonifico (sottrai dal mittente)
        contoMittente.preleva(importo);
        contoDAO.updateSaldo(contoMittente.getId(), contoMittente.getSaldo());
        
        // Aggiungi al destinatario
        try {
            contoDestinatario.versa(importo);
            contoDAO.updateSaldo(contoDestinatario.getId(), contoDestinatario.getSaldo());
        } catch (VersamentoErratoException e) {
            // In caso di errore nel versamento, annulla l'operazione ripristinando il saldo del mittente
            contoMittente.versa(importo);
            contoDAO.updateSaldo(contoMittente.getId(), contoMittente.getSaldo());
            throw new DatabaseException("Errore durante il bonifico: " + e.getMessage());
        }
        
        // Registra la transazione
        Transazione transazione = new Transazione(contoMittente.getId(), Transazione.TipoTransazione.BONIFICO, importo, descrizione);
        transazione.setContoDestinatario(ibanDestinatario);
        Transazione savedTransazione = transazioneDAO.save(transazione);
        
        System.out.printf("💸 Bonifico di €%.2f completato da %s a %s%n", 
                importo.doubleValue(), ibanMittente, ibanDestinatario);
                
        return savedTransazione;
    }
    
    /**
     * Ottiene tutte le transazioni di un conto
     */
    public List<Transazione> getTransazioniConto(String iban) throws DatabaseException {
        Optional<ContoCorrente> contoOpt = contoDAO.findByIban(iban);
        if (contoOpt.isEmpty()) {
            throw new DatabaseException("Conto corrente non trovato");
        }
        
        ContoCorrente conto = contoOpt.get();
        return transazioneDAO.findByContoId(conto.getId());
    }
    
    /**
     * Ottiene le transazioni di un conto filtrate per tipo
     */
    public List<Transazione> getTransazioniContoByTipo(String iban, Transazione.TipoTransazione tipo) 
            throws DatabaseException {
        Optional<ContoCorrente> contoOpt = contoDAO.findByIban(iban);
        if (contoOpt.isEmpty()) {
            throw new DatabaseException("Conto corrente non trovato");
        }
        
        ContoCorrente conto = contoOpt.get();
        return transazioneDAO.findByContoIdAndTipo(conto.getId(), tipo);
    }
    
    /**
     * Ottiene le transazioni di un conto in un periodo
     */
    public List<Transazione> getTransazioniContoByPeriodo(String iban, LocalDateTime inizio, LocalDateTime fine) 
            throws DatabaseException {
        Optional<ContoCorrente> contoOpt = contoDAO.findByIban(iban);
        if (contoOpt.isEmpty()) {
            throw new DatabaseException("Conto corrente non trovato");
        }
        
        ContoCorrente conto = contoOpt.get();
        return transazioneDAO.findByContoIdAndDataBetween(conto.getId(), inizio, fine);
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
     * Aggiunge fondi al conto destinatario
     * @throws VersamentoErratoException se ci sono problemi con il versamento
     */
    private void addFondsToDestination(String iban, BigDecimal importo) 
            throws DatabaseException, VersamentoErratoException {
        Optional<ContoCorrente> contoOpt = contoDAO.findByIban(iban);
        
        if (contoOpt.isEmpty()) {
            throw new DatabaseException("Conto destinatario non trovato");
        }
        
        ContoCorrente conto = contoOpt.get();
        conto.versa(importo);
        contoDAO.updateSaldo(conto.getId(), conto.getSaldo());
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
    
    /**
     * Ottiene tutte le transazioni in un dato periodo
     */
    public List<Transazione> getTransazioniByPeriodo(LocalDateTime inizio, LocalDateTime fine) throws DatabaseException {
        return transazioneDAO.findByDataBetween(inizio, fine);
    }
}
