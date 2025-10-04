package com.bancaapple.api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bancaapple.dao.ContoCorrenteDAO;
import com.bancaapple.dao.TransazioneDAO;
import com.bancaapple.entity.ContoCorrente;
import com.bancaapple.entity.Transazione;
import com.bancaapple.entity.Transazione.StatoTransazione;
import com.bancaapple.entity.Transazione.TipoTransazione;
import com.bancaapple.api.dto.TransazioneDTO;
import com.bancaapple.util.PdfExporter;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Servizio per la gestione delle transazioni tramite API
 */
@Service
public class ApiTransazioneService {

    @Autowired
    private TransazioneDAO transazioneDAO;
    
    @Autowired
    private ContoCorrenteDAO contoCorrenteDAO;
    
    /**
     * Converte un'entità Transazione in DTO
     */
    private TransazioneDTO convertToDTO(Transazione transazione) {
        if (transazione == null) {
            return null;
        }
        
        TransazioneDTO dto = new TransazioneDTO();
        dto.setId(transazione.getId());
        dto.setImporto(transazione.getImporto().doubleValue());
        dto.setData(transazione.getDataTransazione());
        dto.setTipo(transazione.getTipoTransazione().toString());
        dto.setDescrizione(transazione.getDescrizione());
        
        if (transazione.getStato() != null) {
            dto.setStato(transazione.getStato().toString());
        }
        
        if (transazione.getConto() != null) {
            ContoCorrente conto = transazione.getConto();
            dto.setIdConto(conto.getId());
            dto.setNumeroConto(conto.getIban());
        }
        
        // Per gestire i bonifici, il conto destinatario è memorizzato come stringa
        dto.setNumeroContoRiferimento(transazione.getContoDestinatario());
        
        return dto;
    }
    
    /**
     * Ottiene tutte le transazioni di un conto
     */
    public List<TransazioneDTO> getTransazioniByConto(Long idConto) {
        List<Transazione> transazioni = transazioneDAO.findByContoId(idConto);
        return transazioni.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Ottiene una transazione per ID
     */
    public TransazioneDTO getTransazioneById(Long id) {
        Optional<Transazione> transazioneOpt = Optional.ofNullable(transazioneDAO.findById(id));
        return transazioneOpt.map(this::convertToDTO).orElse(null);
    }
    
    /**
     * Ottiene le transazioni filtrate per tipo
     */
    public List<TransazioneDTO> getTransazioniByContoETipo(Long idConto, String tipoStr) {
        TipoTransazione tipo;
        try {
            tipo = TipoTransazione.valueOf(tipoStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            // Tipo non valido, restituisce lista vuota
            return new ArrayList<>();
        }
        
        List<Transazione> transazioni = transazioneDAO.findByContoIdAndTipo(idConto, tipo);
        return transazioni.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Ottiene le ultime N transazioni di un conto
     */
    public List<TransazioneDTO> getUltimeTransazioni(Long idConto, int limit) {
        // Questo metodo non esiste nel TransazioneDAO, quindi dobbiamo prendere tutte le transazioni e limitarle
        List<Transazione> transazioni = transazioneDAO.findByContoId(idConto);
        // Le ordiniamo per data più recente e prendiamo solo le prime 'limit'
        List<Transazione> ultimeTrans = transazioni.stream()
                .sorted((t1, t2) -> t2.getDataTransazione().compareTo(t1.getDataTransazione()))
                .limit(limit)
                .collect(Collectors.toList());
        
        return ultimeTrans.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Genera un report PDF delle transazioni di un conto
     * @return URL del file generato
     */
    public String generaReportPDF(Long idConto) {
        try {
            Optional<ContoCorrente> contoOpt = Optional.ofNullable(contoCorrenteDAO.findById(idConto));
            if (!contoOpt.isPresent()) {
                throw new IllegalArgumentException("Conto non trovato");
            }
            ContoCorrente conto = contoOpt.get();
            
            List<Transazione> transazioni = transazioneDAO.findByContoId(idConto);
            
            // Crea la directory per i report se non esiste
            File reportDir = new File("reports");
            if (!reportDir.exists()) {
                reportDir.mkdir();
            }
            
            // Utilizza il PdfExporter per creare il report
            String fileName = PdfExporter.exportTransactions(conto, transazioni, "reports");
            
            // Restituisce il percorso relativo al file
            return fileName;
            
        } catch (Exception e) {
            throw new RuntimeException("Errore nella generazione del PDF: " + e.getMessage(), e);
        }
    }
}