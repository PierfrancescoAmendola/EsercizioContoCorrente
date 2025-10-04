package com.bancaapple.dao;

import com.bancaapple.entity.Transazione;
import com.bancaapple.exception.DatabaseException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DAO per la gestione delle transazioni
 */
public interface TransazioneDAO extends BaseDAO<Transazione, Long> {
    
    /**
     * Trova tutte le transazioni per un conto specifico
     * @param contoId L'ID del conto
     * @return Lista di transazioni
     * @throws DatabaseException Se si verifica un errore nel database
     */
    List<Transazione> findByContoId(Long contoId) throws DatabaseException;
    
    /**
     * Trova tutte le transazioni per tipo
     * @param tipoTransazione Il tipo di transazione
     * @return Lista di transazioni
     * @throws DatabaseException Se si verifica un errore nel database
     */
    List<Transazione> findByTipo(Transazione.TipoTransazione tipoTransazione) throws DatabaseException;
    
    /**
     * Trova tutte le transazioni tra due date
     * @param inizio Data di inizio
     * @param fine Data di fine
     * @return Lista di transazioni
     * @throws DatabaseException Se si verifica un errore nel database
     */
    List<Transazione> findByDataBetween(LocalDateTime inizio, LocalDateTime fine) throws DatabaseException;
    
    /**
     * Trova tutte le transazioni di bonifico verso un IBAN specifico
     * @param ibanDestinatario IBAN del conto destinatario
     * @return Lista di transazioni
     * @throws DatabaseException Se si verifica un errore nel database
     */
    List<Transazione> findByContoDestinatario(String ibanDestinatario) throws DatabaseException;
    
    /**
     * Trova tutte le transazioni di un conto filtrate per tipo
     * @param contoId L'ID del conto
     * @param tipoTransazione Il tipo di transazione
     * @return Lista di transazioni
     * @throws DatabaseException Se si verifica un errore nel database
     */
    List<Transazione> findByContoIdAndTipo(Long contoId, Transazione.TipoTransazione tipoTransazione) throws DatabaseException;
    
    /**
     * Trova tutte le transazioni di un conto in un intervallo di date
     * @param contoId L'ID del conto
     * @param inizio Data di inizio
     * @param fine Data di fine
     * @return Lista di transazioni
     * @throws DatabaseException Se si verifica un errore nel database
     */
    List<Transazione> findByContoIdAndDataBetween(Long contoId, LocalDateTime inizio, LocalDateTime fine) throws DatabaseException;
    
    /**
     * Trova tutte le transazioni in stato specifico
     * @param stato Lo stato della transazione
     * @return Lista di transazioni
     * @throws DatabaseException Se si verifica un errore nel database
     */
    List<Transazione> findByStato(Transazione.StatoTransazione stato) throws DatabaseException;
    
    /**
     * Conta il numero di transazioni per un conto
     * @param contoId L'ID del conto
     * @return Il numero di transazioni
     * @throws DatabaseException Se si verifica un errore nel database
     */
    long countByContoId(Long contoId) throws DatabaseException;
}