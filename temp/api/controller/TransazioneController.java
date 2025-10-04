package com.bancaapple.api.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bancaapple.api.dto.TransazioneDTO;
import com.bancaapple.api.service.ApiTransazioneService;

import java.util.List;

/**
 * Controller REST per la gestione delle transazioni
 */
@RestController
@RequestMapping("/api/transazioni")
public class TransazioneController {

    @Autowired
    private ApiTransazioneService transazioneService;
    
    /**
     * Ottiene tutte le transazioni di un conto
     * @param idConto ID del conto corrente
     * @return lista di transazioni
     */
    @GetMapping("/conto/{idConto}")
    public ResponseEntity<List<TransazioneDTO>> getTransazioniByConto(@PathVariable Long idConto) {
        List<TransazioneDTO> transazioni = transazioneService.getTransazioniByConto(idConto);
        return ResponseEntity.ok(transazioni);
    }
    
    /**
     * Ottiene i dettagli di una transazione
     * @param id ID della transazione
     * @return dettagli della transazione
     */
    @GetMapping("/{id}")
    public ResponseEntity<TransazioneDTO> getTransazione(@PathVariable Long id) {
        TransazioneDTO transazione = transazioneService.getTransazioneById(id);
        if (transazione == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(transazione);
    }
    
    /**
     * Ottiene le transazioni filtrate per tipo
     * @param idConto ID del conto corrente
     * @param tipo tipo di transazione
     * @return lista di transazioni filtrate
     */
    @GetMapping("/conto/{idConto}/tipo/{tipo}")
    public ResponseEntity<List<TransazioneDTO>> getTransazioniByContoETipo(
            @PathVariable Long idConto, 
            @PathVariable String tipo) {
        List<TransazioneDTO> transazioni = transazioneService.getTransazioniByContoETipo(idConto, tipo);
        return ResponseEntity.ok(transazioni);
    }
    
    /**
     * Ottiene le ultime N transazioni di un conto
     * @param idConto ID del conto corrente
     * @param limit numero di transazioni da ottenere
     * @return lista delle ultime transazioni
     */
    @GetMapping("/conto/{idConto}/ultime")
    public ResponseEntity<List<TransazioneDTO>> getUltimeTransazioni(
            @PathVariable Long idConto, 
            @RequestParam(defaultValue = "10") Integer limit) {
        List<TransazioneDTO> transazioni = transazioneService.getUltimeTransazioni(idConto, limit);
        return ResponseEntity.ok(transazioni);
    }
    
    /**
     * Esporta le transazioni in formato PDF (restituisce il link al file)
     * @param idConto ID del conto corrente
     * @return URL del file PDF generato
     */
    @GetMapping("/conto/{idConto}/export")
    public ResponseEntity<String> esportaTransazioniPDF(@PathVariable Long idConto) {
        String pdfUrl = transazioneService.generaReportPDF(idConto);
        return ResponseEntity.ok(pdfUrl);
    }
}