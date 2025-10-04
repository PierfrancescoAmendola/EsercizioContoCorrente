package com.bancaapple.dao.impl;

import com.bancaapple.dao.PersonaDAO;
import com.bancaapple.entity.Persona;
import com.bancaapple.exception.DatabaseException;
import com.bancaapple.config.DatabaseConfig;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementazione del DAO per Persona
 */
public class PersonaDAOImpl implements PersonaDAO {
    
    private final DatabaseConfig dbConfig;
    
    public PersonaDAOImpl() {
        this.dbConfig = DatabaseConfig.getInstance();
    }
    
    @Override
    public Persona save(Persona persona) throws DatabaseException {
        String sql = "INSERT INTO persone (user_id, nome, cognome, codice_fiscale, cap, indirizzo, telefono, data_nascita, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setObject(1, persona.getUserId());
            stmt.setString(2, persona.getNome());
            stmt.setString(3, persona.getCognome());
            stmt.setString(4, persona.getCodiceFiscale());
            stmt.setString(5, persona.getCap());
            stmt.setString(6, persona.getIndirizzo());
            stmt.setString(7, persona.getTelefono());
            stmt.setDate(8, persona.getDataNascita() != null ? Date.valueOf(persona.getDataNascita()) : null);
            stmt.setTimestamp(9, Timestamp.valueOf(persona.getCreatedAt() != null ? persona.getCreatedAt() : LocalDateTime.now()));
            stmt.setTimestamp(10, Timestamp.valueOf(persona.getUpdatedAt() != null ? persona.getUpdatedAt() : LocalDateTime.now()));
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Creazione persona fallita, nessuna riga inserita");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    persona.setId(generatedKeys.getLong(1));
                    return persona;
                } else {
                    throw new DatabaseException("Creazione persona fallita, ID non ottenuto");
                }
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel salvataggio della persona", e);
        }
    }
    
    @Override
    public Persona update(Persona persona) throws DatabaseException {
        String sql = "UPDATE persone SET user_id = ?, nome = ?, cognome = ?, codice_fiscale = ?, cap = ?, indirizzo = ?, telefono = ?, data_nascita = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setObject(1, persona.getUserId());
            stmt.setString(2, persona.getNome());
            stmt.setString(3, persona.getCognome());
            stmt.setString(4, persona.getCodiceFiscale());
            stmt.setString(5, persona.getCap());
            stmt.setString(6, persona.getIndirizzo());
            stmt.setString(7, persona.getTelefono());
            stmt.setDate(8, persona.getDataNascita() != null ? Date.valueOf(persona.getDataNascita()) : null);
            stmt.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(10, persona.getId());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Aggiornamento persona fallito, persona non trovata");
            }
            
            persona.setUpdatedAt(LocalDateTime.now());
            return persona;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nell'aggiornamento della persona", e);
        }
    }
    
    @Override
    public Optional<Persona> findById(Long id) throws DatabaseException {
        String sql = "SELECT * FROM persone WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPersona(rs));
                }
                return Optional.empty();
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca della persona per ID", e);
        }
    }
    
    @Override
    public Optional<Persona> findByCodiceFiscale(String codiceFiscale) throws DatabaseException {
        String sql = "SELECT * FROM persone WHERE codice_fiscale = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codiceFiscale);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPersona(rs));
                }
                return Optional.empty();
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca della persona per codice fiscale", e);
        }
    }
    
    @Override
    public Optional<Persona> findByUserId(Long userId) throws DatabaseException {
        String sql = "SELECT * FROM persone WHERE user_id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPersona(rs));
                }
                return Optional.empty();
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca della persona per user ID", e);
        }
    }
    
    @Override
    public List<Persona> findByCap(String cap) throws DatabaseException {
        String sql = "SELECT * FROM persone WHERE cap = ? ORDER BY cognome, nome";
        List<Persona> persone = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, cap);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    persone.add(mapResultSetToPersona(rs));
                }
            }
            
            return persone;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca delle persone per CAP", e);
        }
    }
    
    @Override
    public List<Persona> searchByName(String searchTerm) throws DatabaseException {
        String sql = "SELECT * FROM persone WHERE LOWER(nome) LIKE LOWER(?) OR LOWER(cognome) LIKE LOWER(?) ORDER BY cognome, nome";
        List<Persona> persone = new ArrayList<>();
        String searchPattern = "%" + searchTerm + "%";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    persone.add(mapResultSetToPersona(rs));
                }
            }
            
            return persone;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella ricerca delle persone per nome", e);
        }
    }
    
    @Override
    public List<Persona> findAll() throws DatabaseException {
        String sql = "SELECT * FROM persone ORDER BY cognome, nome";
        List<Persona> persone = new ArrayList<>();
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                persone.add(mapResultSetToPersona(rs));
            }
            
            return persone;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel recupero di tutte le persone", e);
        }
    }
    
    @Override
    public boolean deleteById(Long id) throws DatabaseException {
        String sql = "DELETE FROM persone WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nell'eliminazione della persona", e);
        }
    }
    
    @Override
    public boolean existsById(Long id) throws DatabaseException {
        String sql = "SELECT 1 FROM persone WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella verifica esistenza persona", e);
        }
    }
    
    @Override
    public boolean existsByCodiceFiscale(String codiceFiscale) throws DatabaseException {
        String sql = "SELECT 1 FROM persone WHERE codice_fiscale = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codiceFiscale);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nella verifica esistenza codice fiscale", e);
        }
    }
    
    @Override
    public long count() throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM persone";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
            
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel conteggio delle persone", e);
        }
    }
    
    /**
     * Mappa un ResultSet a un oggetto Persona
     */
    private Persona mapResultSetToPersona(ResultSet rs) throws SQLException {
        Persona persona = new Persona();
        persona.setId(rs.getLong("id"));
        
        Long userId = rs.getLong("user_id");
        if (!rs.wasNull()) {
            persona.setUserId(userId);
        }
        
        persona.setNome(rs.getString("nome"));
        persona.setCognome(rs.getString("cognome"));
        persona.setCodiceFiscale(rs.getString("codice_fiscale"));
        persona.setCap(rs.getString("cap"));
        persona.setIndirizzo(rs.getString("indirizzo"));
        persona.setTelefono(rs.getString("telefono"));
        
        Date dataNascita = rs.getDate("data_nascita");
        if (dataNascita != null) {
            persona.setDataNascita(dataNascita.toLocalDate());
        }
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            persona.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            persona.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return persona;
    }
}
