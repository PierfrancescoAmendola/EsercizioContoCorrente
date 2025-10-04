package com.bancaapple.dao;

import com.bancaapple.entity.Persona;
import com.bancaapple.exception.DatabaseException;
import java.util.List;
import java.util.Optional;

/**
 * DAO per gestione Persona
 */
public interface PersonaDAO extends BaseDAO<Persona, Long> {
    
    /**
     * Trova una persona per codice fiscale
     * @param codiceFiscale Il codice fiscale
     * @return Optional contenente la persona se trovata
     * @throws DatabaseException Se si verifica un errore nel database
     */
    Optional<Persona> findByCodiceFiscale(String codiceFiscale) throws DatabaseException;
    
    /**
     * Trova una persona per user ID
     * @param userId L'ID dell'utente associato
     * @return Optional contenente la persona se trovata
     * @throws DatabaseException Se si verifica un errore nel database
     */
    Optional<Persona> findByUserId(Long userId) throws DatabaseException;
    
    /**
     * Trova tutte le persone per CAP
     * @param cap Il CAP
     * @return Lista delle persone con quel CAP
     * @throws DatabaseException Se si verifica un errore nel database
     */
    List<Persona> findByCap(String cap) throws DatabaseException;
    
    /**
     * Cerca persone per nome o cognome (ricerca parziale)
     * @param searchTerm Il termine di ricerca
     * @return Lista delle persone trovate
     * @throws DatabaseException Se si verifica un errore nel database
     */
    List<Persona> searchByName(String searchTerm) throws DatabaseException;
    
    /**
     * Verifica se esiste una persona con il codice fiscale specificato
     * @param codiceFiscale Il codice fiscale da verificare
     * @return true se il codice fiscale esiste
     * @throws DatabaseException Se si verifica un errore nel database
     */
    boolean existsByCodiceFiscale(String codiceFiscale) throws DatabaseException;
}
