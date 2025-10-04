package com.bancaapple.dao;

import com.bancaapple.entity.User;
import com.bancaapple.exception.DatabaseException;
import java.util.Optional;

/**
 * DAO per gestione User
 */
public interface UserDAO extends BaseDAO<User, Long> {
    
    /**
     * Trova un utente per username
     * @param username Il nome utente
     * @return Optional contenente l'utente se trovato
     * @throws DatabaseException Se si verifica un errore nel database
     */
    Optional<User> findByUsername(String username) throws DatabaseException;
    
    /**
     * Trova un utente per email
     * @param email L'email dell'utente
     * @return Optional contenente l'utente se trovato
     * @throws DatabaseException Se si verifica un errore nel database
     */
    Optional<User> findByEmail(String email) throws DatabaseException;
    
    /**
     * Verifica se esiste un utente con il nome utente specificato
     * @param username Il nome utente da verificare
     * @return true se l'username esiste
     * @throws DatabaseException Se si verifica un errore nel database
     */
    boolean existsByUsername(String username) throws DatabaseException;
    
    /**
     * Verifica se esiste un utente con l'email specificata
     * @param email L'email da verificare
     * @return true se l'email esiste
     * @throws DatabaseException Se si verifica un errore nel database
     */
    boolean existsByEmail(String email) throws DatabaseException;
    
    /**
     * Aggiorna l'ultimo login dell'utente
     * @param userId L'ID dell'utente
     * @throws DatabaseException Se si verifica un errore nel database
     */
    void updateLastLogin(Long userId) throws DatabaseException;
}
