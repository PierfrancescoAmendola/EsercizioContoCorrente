package com.bancaapple.api.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bancaapple.dao.ContoCorrenteDAO;
import com.bancaapple.entity.ContoCorrente;
import com.bancaapple.entity.Persona;
import com.bancaapple.api.dto.ContoCorrenteDTO;
import com.bancaapple.api.service.ApiContoService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller REST per la gestione dei conti correnti
 */
@RestController
@RequestMapping("/api/conti")
public class ContoController {

    @Autowired
    private ApiContoService contoService;
    
    /**
     * Ottiene tutti i conti di un utente
     * @param idPersona ID della persona proprietaria dei conti
     * @return lista di conti correnti
     */
    @GetMapping("/persona/{idPersona}")
    public ResponseEntity<List<ContoCorrenteDTO>> getContiByPersona(@PathVariable Long idPersona) {
        List<ContoCorrenteDTO> conti = contoService.getContiByPersonaId(idPersona);
        return ResponseEntity.ok(conti);
    }
    
    /**
     * Ottiene i dettagli di un conto corrente
     * @param id ID del conto corrente
     * @return dettagli del conto corrente
     */
    @GetMapping("/{id}")
    public ResponseEntity<ContoCorrenteDTO> getConto(@PathVariable Long id) {
        ContoCorrenteDTO conto = contoService.getContoById(id);
        if (conto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(conto);
    }
    
    /**
     * Effettua un versamento sul conto
     * @param id ID del conto
     * @param importo importo da versare
     * @return risultato dell'operazione
     */
    @PostMapping("/{id}/versamento")
    public ResponseEntity<?> versamento(@PathVariable Long id, @RequestParam Double importo) {
        try {
            ContoCorrenteDTO conto = contoService.effettuaVersamento(id, importo);
            return ResponseEntity.ok(conto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Errore nel versamento: " + e.getMessage());
        }
    }
    
    /**
     * Effettua un prelievo dal conto
     * @param id ID del conto
     * @param importo importo da prelevare
     * @return risultato dell'operazione
     */
    @PostMapping("/{id}/prelievo")
    public ResponseEntity<?> prelievo(@PathVariable Long id, @RequestParam Double importo) {
        try {
            ContoCorrenteDTO conto = contoService.effettuaPrelievo(id, importo);
            return ResponseEntity.ok(conto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Errore nel prelievo: " + e.getMessage());
        }
    }
    
    /**
     * Effettua un bonifico tra due conti
     * @param idMittente ID del conto mittente
     * @param idDestinatario ID del conto destinatario
     * @param importo importo da trasferire
     * @param causale causale del bonifico
     * @return risultato dell'operazione
     */
    @PostMapping("/{idMittente}/bonifico/{idDestinatario}")
    public ResponseEntity<?> bonifico(
            @PathVariable Long idMittente, 
            @PathVariable Long idDestinatario, 
            @RequestParam Double importo,
            @RequestParam(required = false) String causale) {
        try {
            ContoCorrenteDTO conto = contoService.effettuaBonifico(idMittente, idDestinatario, importo, causale);
            return ResponseEntity.ok(conto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Errore nel bonifico: " + e.getMessage());
        }
    }
}