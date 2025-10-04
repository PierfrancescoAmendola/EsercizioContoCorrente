package com.bancaapple.api.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bancaapple.api.dto.NotificaDTO;
import com.bancaapple.api.service.ApiNotificaService;

import java.util.List;

/**
 * Controller REST per la gestione delle notifiche
 */
@RestController
@RequestMapping("/api/notifiche")
public class NotificaController {

    @Autowired
    private ApiNotificaService notificaService;
    
    /**
     * Ottiene tutte le notifiche di un utente
     * @param idPersona ID dell'utente
     * @return lista di notifiche
     */
    @GetMapping("/persona/{idPersona}")
    public ResponseEntity<List<NotificaDTO>> getNotificheByPersona(@PathVariable Long idPersona) {
        List<NotificaDTO> notifiche = notificaService.getNotificheByPersonaId(idPersona);
        return ResponseEntity.ok(notifiche);
    }
    
    /**
     * Ottiene una notifica per ID
     * @param id ID della notifica
     * @return dettagli della notifica
     */
    @GetMapping("/{id}")
    public ResponseEntity<NotificaDTO> getNotifica(@PathVariable Long id) {
        NotificaDTO notifica = notificaService.getNotificaById(id);
        if (notifica == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(notifica);
    }
    
    /**
     * Segna una notifica come letta
     * @param id ID della notifica
     * @return dettagli della notifica aggiornata
     */
    @PostMapping("/{id}/letta")
    public ResponseEntity<NotificaDTO> segnaComeLetta(@PathVariable Long id) {
        NotificaDTO notifica = notificaService.segnaComeLetta(id);
        if (notifica == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(notifica);
    }
    
    /**
     * Segna tutte le notifiche di un utente come lette
     * @param idPersona ID dell'utente
     * @return numero di notifiche aggiornate
     */
    @PostMapping("/persona/{idPersona}/leggiTutte")
    public ResponseEntity<Integer> segnaComeLetteTutte(@PathVariable Long idPersona) {
        int count = notificaService.segnaComeLetteTutte(idPersona);
        return ResponseEntity.ok(count);
    }
    
    /**
     * Elimina una notifica
     * @param id ID della notifica
     * @return esito dell'operazione
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> eliminaNotifica(@PathVariable Long id) {
        boolean success = notificaService.eliminaNotifica(id);
        if (!success) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(true);
    }
    
    /**
     * Crea una nuova notifica personalizzata
     * @param notifica dati della notifica
     * @return dettagli della notifica creata
     */
    @PostMapping
    public ResponseEntity<NotificaDTO> creaNotifica(@RequestBody NotificaDTO notifica) {
        try {
            NotificaDTO nuovaNotifica = notificaService.creaNotifica(notifica);
            return ResponseEntity.ok(nuovaNotifica);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    /**
     * Ottiene il conteggio delle notifiche non lette per un utente
     * @param idPersona ID dell'utente
     * @return conteggio delle notifiche non lette
     */
    @GetMapping("/persona/{idPersona}/conteggio")
    public ResponseEntity<Integer> getConteggioNotificheNonLette(@PathVariable Long idPersona) {
        int count = notificaService.getConteggioNotificheNonLette(idPersona);
        return ResponseEntity.ok(count);
    }
}