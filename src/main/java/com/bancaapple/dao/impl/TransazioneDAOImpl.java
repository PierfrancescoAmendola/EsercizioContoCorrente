package com.bancaapple.dao.impl;

import com.bancaapple.dao.TransazioneDAO;
import com.bancaapple.entity.Transazione;
import com.bancaapple.exception.DatabaseException;
import com.bancaapple.config.DatabaseConfig;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementazione del DAO per gestione Transazioni
 */
public class TransazioneDAOImpl implements TransazioneDAO {
    
    private final DatabaseConfig dbConfig;
    
    public TransazioneDAOImpl() {
        this.dbConfig = DatabaseConfig.getInstance();
    }
    
    @Override
    public Transazione save(Transazione transazione) throws DatabaseException {
        String sql = "INSERT INTO transazioni (conto_id, tipo_transazione, importo, descrizione, " +
                     "data_transazione, conto_destinatario, stato) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, transazione.getContoId());
            stmt.setString(2, transazione.getTipoTransazione().name());
            stmt.setBigDecimal(3, transazione.getImporto());
            stmt.setString(4, transazione.getDescrizione());
            
            LocalDateTime dataTransazione = transazione.getDataTransazione();
            if (dataTransazione == null) {
                dataTransazione = LocalDateTime.now();
            }
            stmt.setTimestamp(5, Timestamp.valueOf(dataTransazione));
            
            stmt.setString(6, transazione.getContoDestinatario());
            stmt.setString(7, transazione.getStato().name());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Creazione transazione fallita, nessuna riga inserita");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    transazione.setId(generatedKeys.getLong(1));
                    return transazione;
                } else {
                    throw new DatabaseException("Creazione transazione fallita, ID non ottenuto");
                }
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel salvataggio della transazione", e);
        }
    }
    
    @Override
    public Transazione update(Transazione transazione) throws DatabaseException {
        String sql = "UPDATE transazioni SET conto_id = ?, tipo_transazione = ?, importo = ?, " +
                     "descrizione = ?, data_transazione = ?, conto_destinatario = ?, stato = ? " +
                     "WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, transazione.getContoId());
            stmt.setString(2, transazione.getTipoTransazione().name());
            stmt.setBigDecimal(3, transazione.getImporto());
            stmt.setString(4, transazione.getDescrizione());
            stmt.setTimestamp(5, Timestamp.valueOf(transazione.getDataTransazione()));
            stmt.setString(6, transazione.getContoDestinatario());
            stmt.setString(7, transazione.getStato().name());
            stmt.setLong(8, transazione.getId());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Aggiornamento transazione fallito, transazione non trovata");
            }
            
            return transazione;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nell'aggiornamento della transazione", e);
        }
    }
    
    @Override
    public Optional<Transazione> findById(Long id) throws DatabaseException {
        String sql = "SELECT * FROM transazioni WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToTransazione(rs));
                }
                return Optional.empty();
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca della transazione per ID", e);
        }
    }
    
    @Override
    public List<Transazione> findByContoId(Long contoId) throws DatabaseException {
        String sql = "SELECT * FROM transazioni WHERE conto_id = ? ORDER BY data_transazione DESC";
        List<Transazione> transazioni = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, contoId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transazioni.add(mapResultSetToTransazione(rs));
                }
            }
            
            return transazioni;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca delle transazioni per conto", e);
        }
    }
    
    @Override
    public List<Transazione> findByTipo(Transazione.TipoTransazione tipoTransazione) throws DatabaseException {
        String sql = "SELECT * FROM transazioni WHERE tipo_transazione = ? ORDER BY data_transazione DESC";
        List<Transazione> transazioni = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, tipoTransazione.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transazioni.add(mapResultSetToTransazione(rs));
                }
            }
            
            return transazioni;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca delle transazioni per tipo", e);
        }
    }
    
    @Override
    public List<Transazione> findByDataBetween(LocalDateTime inizio, LocalDateTime fine) throws DatabaseException {
        String sql = "SELECT * FROM transazioni WHERE data_transazione BETWEEN ? AND ? ORDER BY data_transazione DESC";
        List<Transazione> transazioni = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(inizio));
            stmt.setTimestamp(2, Timestamp.valueOf(fine));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transazioni.add(mapResultSetToTransazione(rs));
                }
            }
            
            return transazioni;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca delle transazioni per intervallo di date", e);
        }
    }
    
    @Override
    public List<Transazione> findByContoDestinatario(String ibanDestinatario) throws DatabaseException {
        String sql = "SELECT * FROM transazioni WHERE conto_destinatario = ? ORDER BY data_transazione DESC";
        List<Transazione> transazioni = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, ibanDestinatario);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transazioni.add(mapResultSetToTransazione(rs));
                }
            }
            
            return transazioni;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca delle transazioni per conto destinatario", e);
        }
    }
    
    @Override
    public List<Transazione> findByContoIdAndTipo(Long contoId, Transazione.TipoTransazione tipoTransazione) 
            throws DatabaseException {
        String sql = "SELECT * FROM transazioni WHERE conto_id = ? AND tipo_transazione = ? ORDER BY data_transazione DESC";
        List<Transazione> transazioni = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, contoId);
            stmt.setString(2, tipoTransazione.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transazioni.add(mapResultSetToTransazione(rs));
                }
            }
            
            return transazioni;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca delle transazioni per conto e tipo", e);
        }
    }
    
    @Override
    public List<Transazione> findByContoIdAndDataBetween(Long contoId, LocalDateTime inizio, LocalDateTime fine) 
            throws DatabaseException {
        String sql = "SELECT * FROM transazioni WHERE conto_id = ? AND data_transazione BETWEEN ? AND ? " +
                     "ORDER BY data_transazione DESC";
        List<Transazione> transazioni = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, contoId);
            stmt.setTimestamp(2, Timestamp.valueOf(inizio));
            stmt.setTimestamp(3, Timestamp.valueOf(fine));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transazioni.add(mapResultSetToTransazione(rs));
                }
            }
            
            return transazioni;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca delle transazioni per conto e intervallo di date", e);
        }
    }
    
    @Override
    public List<Transazione> findByStato(Transazione.StatoTransazione stato) throws DatabaseException {
        String sql = "SELECT * FROM transazioni WHERE stato = ? ORDER BY data_transazione DESC";
        List<Transazione> transazioni = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, stato.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transazioni.add(mapResultSetToTransazione(rs));
                }
            }
            
            return transazioni;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca delle transazioni per stato", e);
        }
    }
    
    @Override
    public long countByContoId(Long contoId) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM transazioni WHERE conto_id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, contoId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
                return 0;
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel conteggio delle transazioni per conto", e);
        }
    }
    
    @Override
    public List<Transazione> findAll() throws DatabaseException {
        String sql = "SELECT * FROM transazioni ORDER BY data_transazione DESC";
        List<Transazione> transazioni = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                transazioni.add(mapResultSetToTransazione(rs));
            }
            
            return transazioni;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel recupero di tutte le transazioni", e);
        }
    }
    
    @Override
    public boolean deleteById(Long id) throws DatabaseException {
        String sql = "DELETE FROM transazioni WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nell'eliminazione della transazione", e);
        }
    }
    
    @Override
    public boolean existsById(Long id) throws DatabaseException {
        String sql = "SELECT 1 FROM transazioni WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella verifica esistenza transazione", e);
        }
    }
    
    @Override
    public long count() throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM transazioni";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel conteggio delle transazioni", e);
        }
    }
    
    /**
     * Mappa un ResultSet a un oggetto Transazione
     */
    private Transazione mapResultSetToTransazione(ResultSet rs) throws SQLException {
        Transazione transazione = new Transazione();
        transazione.setId(rs.getLong("id"));
        transazione.setContoId(rs.getLong("conto_id"));
        transazione.setTipoTransazione(Transazione.TipoTransazione.valueOf(rs.getString("tipo_transazione")));
        transazione.setImporto(rs.getBigDecimal("importo"));
        transazione.setDescrizione(rs.getString("descrizione"));
        
        Timestamp dataTransazione = rs.getTimestamp("data_transazione");
        if (dataTransazione != null) {
            transazione.setDataTransazione(dataTransazione.toLocalDateTime());
        }
        
        transazione.setContoDestinatario(rs.getString("conto_destinatario"));
        transazione.setStato(Transazione.StatoTransazione.valueOf(rs.getString("stato")));
        
        return transazione;
    }
}