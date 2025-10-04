package com.bancaapple.dao;

import com.bancaapple.entity.Notifica;
import java.util.List;
import java.util.Optional;

/**
 * DAO per la gestione delle notifiche
 */
public interface NotificaDAO {
    
    /**
     * Salva una notifica nel database
     * @param notifica la notifica da salvare
     * @return la notifica salvata con ID generato
     */
    Notifica save(Notifica notifica);
    
    /**
     * Trova una notifica per ID
     * @param id l'ID della notifica
     * @return la notifica trovata, o Optional vuoto
     */
    Optional<Notifica> findById(Long id);
    
    /**
     * Trova tutte le notifiche di un utente
     * @param userId l'ID dell'utente
     * @return lista delle notifiche dell'utente
     */
    List<Notifica> findByUserId(Long userId);
    
    /**
     * Trova le notifiche non lette di un utente
     * @param userId l'ID dell'utente
     * @return lista delle notifiche non lette
     */
    List<Notifica> findUnreadByUserId(Long userId);
    
    /**
     * Segna una notifica come letta
     * @param id l'ID della notifica
     * @return true se l'operazione è avvenuta con successo
     */
    boolean markAsRead(Long id);
    
    /**
     * Segna tutte le notifiche di un utente come lette
     * @param userId l'ID dell'utente
     * @return numero di notifiche marcate come lette
     */
    int markAllAsRead(Long userId);
    
    /**
     * Elimina una notifica
     * @param id l'ID della notifica da eliminare
     * @return true se l'eliminazione è avvenuta con successo
     */
    boolean delete(Long id);
    
    /**
     * Elimina tutte le notifiche lette più vecchie di X giorni
     * @param days numero di giorni
     * @return numero di notifiche eliminate
     */
    int deleteOlderThan(int days);
}