package com.bancaapple.dao.impl;

import com.bancaapple.dao.ContoCorrenteDAO;
import com.bancaapple.entity.ContoCorrente;
import com.bancaapple.exception.DatabaseException;
import com.bancaapple.config.DatabaseConfig;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementazione del DAO per ContoCorrente
 */
public class ContoCorrenteDAOImpl implements ContoCorrenteDAO {
    
    private final DatabaseConfig dbConfig;
    
    public ContoCorrenteDAOImpl() {
        this.dbConfig = DatabaseConfig.getInstance();
    }
    
    @Override
    public ContoCorrente save(ContoCorrente conto) throws DatabaseException {
        String sql = "INSERT INTO conti_correnti (iban, persona_id, saldo, tipo_conto, is_active, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, conto.getIban());
            stmt.setLong(2, conto.getPersonaId());
            stmt.setBigDecimal(3, conto.getSaldo());
            stmt.setString(4, conto.getTipoConto().name());
            stmt.setBoolean(5, conto.isActive());
            stmt.setTimestamp(6, Timestamp.valueOf(conto.getCreatedAt() != null ? conto.getCreatedAt() : LocalDateTime.now()));
            stmt.setTimestamp(7, Timestamp.valueOf(conto.getUpdatedAt() != null ? conto.getUpdatedAt() : LocalDateTime.now()));
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Creazione conto corrente fallita, nessuna riga inserita");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    conto.setId(generatedKeys.getLong(1));
                    return conto;
                } else {
                    throw new DatabaseException("Creazione conto corrente fallita, ID non ottenuto");
                }
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel salvataggio del conto corrente", e);
        }
    }
    
    @Override
    public ContoCorrente update(ContoCorrente conto) throws DatabaseException {
        String sql = "UPDATE conti_correnti SET iban = ?, persona_id = ?, saldo = ?, tipo_conto = ?, is_active = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, conto.getIban());
            stmt.setLong(2, conto.getPersonaId());
            stmt.setBigDecimal(3, conto.getSaldo());
            stmt.setString(4, conto.getTipoConto().name());
            stmt.setBoolean(5, conto.isActive());
            stmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(7, conto.getId());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Aggiornamento conto corrente fallito, conto non trovato");
            }
            
            conto.setUpdatedAt(LocalDateTime.now());
            return conto;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nell'aggiornamento del conto corrente", e);
        }
    }
    
    @Override
    public Optional<ContoCorrente> findById(Long id) throws DatabaseException {
        String sql = "SELECT * FROM conti_correnti WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToContoCorrente(rs));
                }
                return Optional.empty();
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca del conto corrente per ID", e);
        }
    }
    
    @Override
    public Optional<ContoCorrente> findByIban(String iban) throws DatabaseException {
        String sql = "SELECT * FROM conti_correnti WHERE iban = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, iban);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToContoCorrente(rs));
                }
                return Optional.empty();
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca del conto corrente per IBAN", e);
        }
    }
    
    @Override
    public List<ContoCorrente> findByPersonaId(Long personaId) throws DatabaseException {
        String sql = "SELECT * FROM conti_correnti WHERE persona_id = ? ORDER BY created_at DESC";
        List<ContoCorrente> conti = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, personaId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    conti.add(mapResultSetToContoCorrente(rs));
                }
            }
            
            return conti;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca dei conti correnti per persona", e);
        }
    }
    
    @Override
    public List<ContoCorrente> findAllActive() throws DatabaseException {
        String sql = "SELECT * FROM conti_correnti WHERE is_active = true ORDER BY created_at DESC";
        List<ContoCorrente> conti = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                conti.add(mapResultSetToContoCorrente(rs));
            }
            
            return conti;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel recupero dei conti correnti attivi", e);
        }
    }
    
    @Override
    public List<ContoCorrente> findByTipoConto(ContoCorrente.TipoConto tipoConto) throws DatabaseException {
        String sql = "SELECT * FROM conti_correnti WHERE tipo_conto = ? ORDER BY created_at DESC";
        List<ContoCorrente> conti = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, tipoConto.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    conti.add(mapResultSetToContoCorrente(rs));
                }
            }
            
            return conti;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca dei conti correnti per tipo", e);
        }
    }
    
    @Override
    public void updateSaldo(Long contoId, BigDecimal nuovoSaldo) throws DatabaseException {
        String sql = "UPDATE conti_correnti SET saldo = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBigDecimal(1, nuovoSaldo);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(3, contoId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Aggiornamento saldo fallito, conto non trovato");
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nell'aggiornamento del saldo", e);
        }
    }
    
    @Override
    public boolean existsByIban(String iban) throws DatabaseException {
        String sql = "SELECT 1 FROM conti_correnti WHERE iban = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, iban);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella verifica esistenza IBAN", e);
        }
    }
    
    @Override
    public BigDecimal calculateTotalSaldoByPersona(Long personaId) throws DatabaseException {
        String sql = "SELECT SUM(saldo) FROM conti_correnti WHERE persona_id = ? AND is_active = true";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, personaId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal(1);
                    return total != null ? total : BigDecimal.ZERO;
                }
                return BigDecimal.ZERO;
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel calcolo del saldo totale", e);
        }
    }
    
    @Override
    public void deactivateAccount(Long contoId) throws DatabaseException {
        String sql = "UPDATE conti_correnti SET is_active = false, updated_at = ? WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(2, contoId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Disattivazione conto fallita, conto non trovato");
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella disattivazione del conto", e);
        }
    }
    
    @Override
    public void activateAccount(Long contoId) throws DatabaseException {
        String sql = "UPDATE conti_correnti SET is_active = true, updated_at = ? WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(2, contoId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Attivazione conto fallita, conto non trovato");
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nell'attivazione del conto", e);
        }
    }
    
    @Override
    public List<ContoCorrente> findAll() throws DatabaseException {
        String sql = "SELECT * FROM conti_correnti ORDER BY created_at DESC";
        List<ContoCorrente> conti = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                conti.add(mapResultSetToContoCorrente(rs));
            }
            
            return conti;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel recupero di tutti i conti correnti", e);
        }
    }
    
    @Override
    public boolean deleteById(Long id) throws DatabaseException {
        String sql = "DELETE FROM conti_correnti WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nell'eliminazione del conto corrente", e);
        }
    }
    
    @Override
    public boolean existsById(Long id) throws DatabaseException {
        String sql = "SELECT 1 FROM conti_correnti WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella verifica esistenza conto corrente", e);
        }
    }
    
    @Override
    public long count() throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM conti_correnti";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel conteggio dei conti correnti", e);
        }
    }
    
    /**
     * Mappa un ResultSet a un oggetto ContoCorrente
     */
    private ContoCorrente mapResultSetToContoCorrente(ResultSet rs) throws SQLException {
        ContoCorrente conto = new ContoCorrente();
        conto.setId(rs.getLong("id"));
        conto.setIban(rs.getString("iban"));
        conto.setPersonaId(rs.getLong("persona_id"));
        conto.setSaldo(rs.getBigDecimal("saldo"));
        conto.setTipoConto(ContoCorrente.TipoConto.valueOf(rs.getString("tipo_conto")));
        conto.setActive(rs.getBoolean("is_active"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            conto.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            conto.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return conto;
    }
}
