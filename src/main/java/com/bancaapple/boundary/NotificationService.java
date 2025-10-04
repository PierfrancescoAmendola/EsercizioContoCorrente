package com.bancaapple.boundary;

import com.bancaapple.dao.NotificaDAO;
import com.bancaapple.dao.impl.NotificaDAOImpl;
import com.bancaapple.entity.Notifica;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Servizio per la gestione delle notifiche
 */
public class NotificationService {
    
    private final NotificaDAO notificaDAO;
    
    public NotificationService() {
        this.notificaDAO = new NotificaDAOImpl();
    }
    
    /**
     * Crea una nuova notifica per un utente
     */
    public Notifica creaNotifica(Long userId, String titolo, String messaggio, Notifica.TipoNotifica tipo) {
        Notifica notifica = new Notifica();
        notifica.setUserId(userId);
        notifica.setTitolo(titolo);
        notifica.setMessaggio(messaggio);
        notifica.setTipo(tipo);
        notifica.setDataCreazione(LocalDateTime.now());
        notifica.setLetta(false);
        
        return notificaDAO.save(notifica);
    }
    
    /**
     * Crea una nuova notifica per un utente con link a un'azione
     */
    public Notifica creaNotificaConAction(Long userId, String titolo, String messaggio, 
                                         Notifica.TipoNotifica tipo, String actionLink) {
        Notifica notifica = new Notifica();
        notifica.setUserId(userId);
        notifica.setTitolo(titolo);
        notifica.setMessaggio(messaggio);
        notifica.setTipo(tipo);
        notifica.setDataCreazione(LocalDateTime.now());
        notifica.setLetta(false);
        notifica.setActionLink(actionLink);
        
        return notificaDAO.save(notifica);
    }
    
    /**
     * Crea una notifica per una transazione completata
     */
    public Notifica notificaTransazione(Long userId, String descrizione, double importo) {
        String titolo = "Transazione Completata";
        String messaggio = "La transazione \"" + descrizione + "\" di €" + String.format("%.2f", importo) + 
                          " è stata completata con successo.";
        
        return creaNotifica(userId, titolo, messaggio, Notifica.TipoNotifica.SUCCESS);
    }
    
    /**
     * Crea una notifica per un bonifico inviato
     */
    public Notifica notificaBonificoInviato(Long userId, String beneficiario, double importo) {
        String titolo = "Bonifico Inviato";
        String messaggio = "Bonifico di €" + String.format("%.2f", importo) + 
                          " a " + beneficiario + " eseguito con successo.";
        
        return creaNotifica(userId, titolo, messaggio, Notifica.TipoNotifica.INFO);
    }
    
    /**
     * Crea una notifica per un bonifico ricevuto
     */
    public Notifica notificaBonificoRicevuto(Long userId, String mittente, double importo) {
        String titolo = "Bonifico Ricevuto";
        String messaggio = "Hai ricevuto un bonifico di €" + String.format("%.2f", importo) + 
                          " da " + mittente + ".";
        
        return creaNotifica(userId, titolo, messaggio, Notifica.TipoNotifica.INFO);
    }
    
    /**
     * Ottiene tutte le notifiche di un utente
     */
    public List<Notifica> getNotificheUtente(Long userId) {
        return notificaDAO.findByUserId(userId);
    }
    
    /**
     * Ottiene tutte le notifiche non lette di un utente
     */
    public List<Notifica> getNotificheNonLette(Long userId) {
        return notificaDAO.findUnreadByUserId(userId);
    }
    
    /**
     * Marca una notifica come letta
     */
    public boolean segnaComeLetta(Long notificaId) {
        return notificaDAO.markAsRead(notificaId);
    }
    
    /**
     * Marca tutte le notifiche di un utente come lette
     */
    public int segnaTutteLette(Long userId) {
        return notificaDAO.markAllAsRead(userId);
    }
    
    /**
     * Elimina una notifica
     */
    public boolean eliminaNotifica(Long notificaId) {
        return notificaDAO.delete(notificaId);
    }
    
    /**
     * Elimina le notifiche lette più vecchie di un certo numero di giorni
     */
    public int pulisciNotificheVecchie(int giorni) {
        return notificaDAO.deleteOlderThan(giorni);
    }
    
    /**
     * Ottiene una notifica specifica
     */
    public Optional<Notifica> getNotifica(Long notificaId) {
        return notificaDAO.findById(notificaId);
    }
}