package com.bancaapple.api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bancaapple.dao.NotificaDAO;
import com.bancaapple.entity.Notifica;
import com.bancaapple.api.dto.NotificaDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servizio per la gestione delle notifiche tramite API
 */
@Service
public class ApiNotificaService {

    @Autowired
    private NotificaDAO notificaDAO;
    
    /**
     * Converte un'entità Notifica in DTO
     */
    private NotificaDTO convertToDTO(Notifica notifica) {
        if (notifica == null) {
            return null;
        }
        
        NotificaDTO dto = new NotificaDTO();
        dto.setId(notifica.getId());
        dto.setTitolo(notifica.getTitolo());
        dto.setMessaggio(notifica.getMessaggio());
        dto.setDataCreazione(notifica.getDataCreazione());
        dto.setLetta(notifica.isLetta());
        dto.setTipo(notifica.getTipo());
        dto.setIdPersona(notifica.getIdPersona());
        dto.setIdRiferimento(notifica.getIdRiferimento());
        
        return dto;
    }
    
    /**
     * Converte un DTO in entità Notifica
     */
    private Notifica convertToEntity(NotificaDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Notifica notifica = new Notifica();
        notifica.setId(dto.getId());
        notifica.setTitolo(dto.getTitolo());
        notifica.setMessaggio(dto.getMessaggio());
        notifica.setDataCreazione(dto.getDataCreazione() != null ? dto.getDataCreazione() : LocalDateTime.now());
        notifica.setLetta(dto.getLetta() != null ? dto.getLetta() : false);
        notifica.setTipo(dto.getTipo());
        notifica.setIdPersona(dto.getIdPersona());
        notifica.setIdRiferimento(dto.getIdRiferimento());
        
        return notifica;
    }
    
    /**
     * Ottiene tutte le notifiche di una persona
     */
    public List<NotificaDTO> getNotificheByPersonaId(Long idPersona) {
        List<Notifica> notifiche = notificaDAO.findByPersonaId(idPersona);
        return notifiche.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Ottiene una notifica per ID
     */
    public NotificaDTO getNotificaById(Long id) {
        Notifica notifica = notificaDAO.findById(id);
        return convertToDTO(notifica);
    }
    
    /**
     * Segna una notifica come letta
     */
    public NotificaDTO segnaComeLetta(Long id) {
        Notifica notifica = notificaDAO.findById(id);
        if (notifica == null) {
            return null;
        }
        
        notifica.setLetta(true);
        notificaDAO.update(notifica);
        
        return convertToDTO(notifica);
    }
    
    /**
     * Segna tutte le notifiche di una persona come lette
     * @return numero di notifiche aggiornate
     */
    public int segnaComeLetteTutte(Long idPersona) {
        List<Notifica> notifiche = notificaDAO.findByPersonaIdAndNonLette(idPersona);
        
        for (Notifica notifica : notifiche) {
            notifica.setLetta(true);
            notificaDAO.update(notifica);
        }
        
        return notifiche.size();
    }
    
    /**
     * Elimina una notifica
     * @return true se l'operazione ha avuto successo
     */
    public boolean eliminaNotifica(Long id) {
        Notifica notifica = notificaDAO.findById(id);
        if (notifica == null) {
            return false;
        }
        
        notificaDAO.delete(id);
        return true;
    }
    
    /**
     * Crea una nuova notifica
     */
    public NotificaDTO creaNotifica(NotificaDTO dto) {
        Notifica notifica = convertToEntity(dto);
        
        // Imposta valori predefiniti se necessario
        if (notifica.getDataCreazione() == null) {
            notifica.setDataCreazione(LocalDateTime.now());
        }
        if (notifica.getTipo() == null) {
            notifica.setTipo("GENERALE");
        }
        
        notificaDAO.save(notifica);
        return convertToDTO(notifica);
    }
    
    /**
     * Ottiene il conteggio delle notifiche non lette per una persona
     */
    public int getConteggioNotificheNonLette(Long idPersona) {
        return notificaDAO.countNonLetteByPersonaId(idPersona);
    }
}