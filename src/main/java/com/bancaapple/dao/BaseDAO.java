package com.bancaapple.dao;

import com.bancaapple.exception.DatabaseException;
import java.util.List;
import java.util.Optional;

/**
 * Interfaccia base per tutti i DAO
 * Definisce le operazioni CRUD standard
 */
public interface BaseDAO<T, ID> {
    
    /**
     * Salva un'entità nel database
     * @param entity L'entità da salvare
     * @return L'entità salvata con ID assegnato
     * @throws DatabaseException Se si verifica un errore nel database
     */
    T save(T entity) throws DatabaseException;
    
    /**
     * Aggiorna un'entità nel database
     * @param entity L'entità da aggiornare
     * @return L'entità aggiornata
     * @throws DatabaseException Se si verifica un errore nel database
     */
    T update(T entity) throws DatabaseException;
    
    /**
     * Trova un'entità per ID
     * @param id L'ID dell'entità
     * @return Optional contenente l'entità se trovata
     * @throws DatabaseException Se si verifica un errore nel database
     */
    Optional<T> findById(ID id) throws DatabaseException;
    
    /**
     * Trova tutte le entità
     * @return Lista di tutte le entità
     * @throws DatabaseException Se si verifica un errore nel database
     */
    List<T> findAll() throws DatabaseException;
    
    /**
     * Elimina un'entità per ID
     * @param id L'ID dell'entità da eliminare
     * @return true se l'eliminazione è avvenuta con successo
     * @throws DatabaseException Se si verifica un errore nel database
     */
    boolean deleteById(ID id) throws DatabaseException;
    
    /**
     * Verifica se esiste un'entità con l'ID specificato
     * @param id L'ID da verificare
     * @return true se l'entità esiste
     * @throws DatabaseException Se si verifica un errore nel database
     */
    boolean existsById(ID id) throws DatabaseException;
    
    /**
     * Conta il numero totale di entità
     * @return Il numero di entità
     * @throws DatabaseException Se si verifica un errore nel database
     */
    long count() throws DatabaseException;
}
