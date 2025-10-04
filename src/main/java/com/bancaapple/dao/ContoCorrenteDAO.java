package com.bancaapple.dao;

import com.bancaapple.entity.ContoCorrente;
import com.bancaapple.exception.DatabaseException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * DAO per gestione ContoCorrente
 */
public interface ContoCorrenteDAO extends BaseDAO<ContoCorrente, Long> {
    
    /**
     * Trova un conto corrente per IBAN
     * @param iban L'IBAN del conto
     * @return Optional contenente il conto se trovato
     * @throws DatabaseException Se si verifica un errore nel database
     */
    Optional<ContoCorrente> findByIban(String iban) throws DatabaseException;
    
    /**
     * Trova tutti i conti correnti di una persona
     * @param personaId L'ID della persona
     * @return Lista dei conti correnti
     * @throws DatabaseException Se si verifica un errore nel database
     */
    List<ContoCorrente> findByPersonaId(Long personaId) throws DatabaseException;
    
    /**
     * Trova tutti i conti correnti attivi
     * @return Lista dei conti correnti attivi
     * @throws DatabaseException Se si verifica un errore nel database
     */
    List<ContoCorrente> findAllActive() throws DatabaseException;
    
    /**
     * Trova conti correnti per tipo
     * @param tipoConto Il tipo di conto
     * @return Lista dei conti correnti del tipo specificato
     * @throws DatabaseException Se si verifica un errore nel database
     */
    List<ContoCorrente> findByTipoConto(ContoCorrente.TipoConto tipoConto) throws DatabaseException;
    
    /**
     * Aggiorna il saldo di un conto corrente
     * @param contoId L'ID del conto
     * @param nuovoSaldo Il nuovo saldo
     * @throws DatabaseException Se si verifica un errore nel database
     */
    void updateSaldo(Long contoId, BigDecimal nuovoSaldo) throws DatabaseException;
    
    /**
     * Verifica se esiste un conto corrente con l'IBAN specificato
     * @param iban L'IBAN da verificare
     * @return true se l'IBAN esiste
     * @throws DatabaseException Se si verifica un errore nel database
     */
    boolean existsByIban(String iban) throws DatabaseException;
    
    /**
     * Calcola il saldo totale di tutti i conti di una persona
     * @param personaId L'ID della persona
     * @return Il saldo totale
     * @throws DatabaseException Se si verifica un errore nel database
     */
    BigDecimal calculateTotalSaldoByPersona(Long personaId) throws DatabaseException;
    
    /**
     * Disattiva un conto corrente
     * @param contoId L'ID del conto da disattivare
     * @throws DatabaseException Se si verifica un errore nel database
     */
    void deactivateAccount(Long contoId) throws DatabaseException;
    
    /**
     * Attiva un conto corrente
     * @param contoId L'ID del conto da attivare
     * @throws DatabaseException Se si verifica un errore nel database
     */
    void activateAccount(Long contoId) throws DatabaseException;
}
