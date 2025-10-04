package com.bancaapple.api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bancaapple.dao.ContoCorrenteDAO;
import com.bancaapple.dao.PersonaDAO;
import com.bancaapple.dao.TransazioneDAO;
import com.bancaapple.entity.ContoCorrente;
import com.bancaapple.entity.ContoCorrenteConCarta;
import com.bancaapple.entity.Persona;
import com.bancaapple.entity.Transazione;
import com.bancaapple.entity.Transazione.TipoTransazione;
import com.bancaapple.exception.PrelievoErratoException;
import com.bancaapple.exception.VersamentoErratoException;
import com.bancaapple.api.dto.ContoCorrenteDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Servizio per la gestione delle operazioni sui conti tramite API
 */
@Service
public class ApiContoService {

    @Autowired
    private ContoCorrenteDAO contoCorrenteDAO;
    
    @Autowired
    private PersonaDAO personaDAO;
    
    @Autowired
    private TransazioneDAO transazioneDAO;
    
    /**
     * Converte un'entità ContoCorrente in DTO
     */
    private ContoCorrenteDTO convertToDTO(ContoCorrente conto) {
        if (conto == null) {
            return null;
        }
        
        ContoCorrenteDTO dto = new ContoCorrenteDTO();
        dto.setId(conto.getId());
        dto.setNumeroConto(conto.getIban()); // Usa getIban() invece di getNumeroConto()
        dto.setSaldo(conto.getSaldo().doubleValue()); // Converti BigDecimal a Double
        dto.setTipoConto(conto.getTipoConto().toString());
        dto.setDataCreazione(conto.getCreatedAt()); // Usa getCreatedAt() invece di getDataCreazione()
        
        if (conto.getIntestatario() != null) { // Usa getIntestatario() invece di getPersona()
            Persona p = conto.getIntestatario();
            dto.setIntestatario(p.getNome() + " " + p.getCognome());
            dto.setIdPersona(p.getId());
        }
        
        // Verifica se il conto ha una carta associata
        dto.setCartaAbilitata(conto instanceof ContoCorrenteConCarta);
        
        return dto;
    }
    
    /**
     * Ottiene tutti i conti di una persona
     */
    public List<ContoCorrenteDTO> getContiByPersonaId(Long idPersona) {
        List<ContoCorrente> conti = contoCorrenteDAO.findByPersonaId(idPersona);
        return conti.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Ottiene un conto per ID
     */
    public ContoCorrenteDTO getContoById(Long id) {
        Optional<ContoCorrente> contoOpt = Optional.ofNullable(contoCorrenteDAO.findById(id));
        return contoOpt.map(this::convertToDTO).orElse(null);
    }
    
    /**
     * Effettua un versamento su un conto
     */
    public ContoCorrenteDTO effettuaVersamento(Long idConto, Double importo) throws VersamentoErratoException {
        if (importo <= 0) {
            throw new VersamentoErratoException("L'importo deve essere positivo");
        }
        
        Optional<ContoCorrente> contoOpt = Optional.ofNullable(contoCorrenteDAO.findById(idConto));
        ContoCorrente conto = contoOpt.orElseThrow(() -> new IllegalArgumentException("Conto non trovato"));
        
        // Converti Double a BigDecimal
        BigDecimal importoBigDecimal = BigDecimal.valueOf(importo);
        conto.versa(importoBigDecimal); // Usa versa() invece di versamento()
        contoCorrenteDAO.update(conto);
        
        // Registra la transazione
        Transazione transazione = new Transazione();
        transazione.setDataTransazione(LocalDateTime.now()); // Usa setDataTransazione() invece di setData()
        transazione.setImporto(importoBigDecimal); // Usa BigDecimal
        transazione.setTipoTransazione(TipoTransazione.VERSAMENTO); // Usa setTipoTransazione() invece di setTipo()
        transazione.setConto(conto); // Usa setConto() invece di setContoCorrente()
        transazioneDAO.save(transazione);
        
        return convertToDTO(conto);
    }
    
    /**
     * Effettua un prelievo da un conto
     */
    public ContoCorrenteDTO effettuaPrelievo(Long idConto, Double importo) throws PrelievoErratoException {
        if (importo <= 0) {
            throw new PrelievoErratoException("L'importo deve essere positivo");
        }
        
        Optional<ContoCorrente> contoOpt = Optional.ofNullable(contoCorrenteDAO.findById(idConto));
        ContoCorrente conto = contoOpt.orElseThrow(() -> new IllegalArgumentException("Conto non trovato"));
        
        // Converti Double a BigDecimal e confronta
        BigDecimal importoBigDecimal = BigDecimal.valueOf(importo);
        if (conto.getSaldo().compareTo(importoBigDecimal) < 0) {
            throw new PrelievoErratoException("Saldo insufficiente");
        }
        
        conto.preleva(importoBigDecimal); // Usa preleva() invece di prelievo()
        contoCorrenteDAO.update(conto);
        
        // Registra la transazione
        Transazione transazione = new Transazione();
        transazione.setDataTransazione(LocalDateTime.now()); // Usa setDataTransazione() invece di setData()
        transazione.setImporto(importoBigDecimal); // Usa BigDecimal
        transazione.setTipoTransazione(TipoTransazione.PRELIEVO); // Usa setTipoTransazione() invece di setTipo()
        transazione.setConto(conto); // Usa setConto() invece di setContoCorrente()
        transazioneDAO.save(transazione);
        
        return convertToDTO(conto);
    }
    
    /**
     * Effettua un bonifico tra due conti
     */
    public ContoCorrenteDTO effettuaBonifico(Long idMittente, Long idDestinatario, Double importo, String causale) 
            throws PrelievoErratoException, VersamentoErratoException {
        if (importo <= 0) {
            throw new VersamentoErratoException("L'importo deve essere positivo");
        }
        
        Optional<ContoCorrente> contoMittenteOpt = Optional.ofNullable(contoCorrenteDAO.findById(idMittente));
        Optional<ContoCorrente> contoDestinatarioOpt = Optional.ofNullable(contoCorrenteDAO.findById(idDestinatario));
        
        ContoCorrente contoMittente = contoMittenteOpt.orElseThrow(() -> 
            new IllegalArgumentException("Conto mittente non trovato"));
        ContoCorrente contoDestinatario = contoDestinatarioOpt.orElseThrow(() -> 
            new IllegalArgumentException("Conto destinatario non trovato"));
        
        // Converti Double a BigDecimal e confronta
        BigDecimal importoBigDecimal = BigDecimal.valueOf(importo);
        if (contoMittente.getSaldo().compareTo(importoBigDecimal) < 0) {
            throw new PrelievoErratoException("Saldo insufficiente per il bonifico");
        }
        
        // Effettua il bonifico
        contoMittente.preleva(importoBigDecimal); // Usa preleva() invece di prelievo()
        contoDestinatario.versa(importoBigDecimal); // Usa versa() invece di versamento()
        
        contoCorrenteDAO.update(contoMittente);
        contoCorrenteDAO.update(contoDestinatario);
        
        // Registra le transazioni
        Transazione transazioneUscita = new Transazione();
        transazioneUscita.setDataTransazione(LocalDateTime.now()); // Usa setDataTransazione() invece di setData()
        transazioneUscita.setImporto(importoBigDecimal); // Usa BigDecimal
        transazioneUscita.setTipoTransazione(TipoTransazione.BONIFICO); // Usa BONIFICO
        transazioneUscita.setConto(contoMittente); // Usa setConto() invece di setContoCorrente()
        transazioneUscita.setDescrizione(causale != null ? causale : "Bonifico a " + contoDestinatario.getIban()); // Usa getIban()
        transazioneUscita.setContoDestinatario(contoDestinatario.getIban()); // Salva l'IBAN del destinatario
        transazioneDAO.save(transazioneUscita);
        
        Transazione transazioneEntrata = new Transazione();
        transazioneEntrata.setDataTransazione(LocalDateTime.now()); // Usa setDataTransazione() invece di setData()
        transazioneEntrata.setImporto(importoBigDecimal); // Usa BigDecimal
        transazioneEntrata.setTipoTransazione(TipoTransazione.BONIFICO); // Usa BONIFICO
        transazioneEntrata.setConto(contoDestinatario); // Usa setConto() invece di setContoCorrente()
        transazioneEntrata.setDescrizione(causale != null ? causale : "Bonifico da " + contoMittente.getIban()); // Usa getIban()
        transazioneEntrata.setContoDestinatario(contoMittente.getIban()); // Salva l'IBAN del mittente
        transazioneDAO.save(transazioneEntrata);
        
        return convertToDTO(contoMittente);
    }
}