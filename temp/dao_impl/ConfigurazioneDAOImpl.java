package main.java.com.bancaapple.dao.impl;

import main.java.com.bancaapple.dao.ConfigurazioneDAO;
import main.java.com.bancaapple.entity.Configurazione;
import main.java.com.bancaapple.exception.DatabaseException;
import main.java.com.bancaapple.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

public class ConfigurazioneDAOImpl implements ConfigurazioneDAO {
    
    private final DatabaseConfig dbConfig;
    
    public ConfigurazioneDAOImpl() {
        this.dbConfig = DatabaseConfig.getInstance();
    }

    @Override
    public Optional<Configurazione> getByUserId(Long userId) throws DatabaseException {
        String sql = "SELECT * FROM configurazioni WHERE user_id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Configurazione config = new Configurazione();
                    config.setId(rs.getLong("id"));
                    config.setUserId(rs.getLong("user_id"));
                    config.setTema(Configurazione.Tema.valueOf(rs.getString("tema")));
                    config.setLingua(rs.getString("lingua"));
                    config.setNotificheEmail(rs.getBoolean("notifiche_email"));
                    config.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    config.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                    return Optional.of(config);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel recupero delle configurazioni: " + e.getMessage(), e);
        }
        
        return Optional.empty();
    }

    @Override
    public boolean save(Configurazione configurazione) throws DatabaseException {
        String sql = "INSERT INTO configurazioni (user_id, tema, lingua, notifiche_email) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, configurazione.getUserId());
            stmt.setString(2, configurazione.getTema().name());
            stmt.setString(3, configurazione.getLingua());
            stmt.setBoolean(4, configurazione.isNotificheEmail());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                return false;
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    configurazione.setId(generatedKeys.getLong(1));
                    return true;
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Errore nel salvataggio delle configurazioni: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Configurazione configurazione) throws DatabaseException {
        String sql = "UPDATE configurazioni SET tema = ?, lingua = ?, notifiche_email = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, configurazione.getTema().name());
            stmt.setString(2, configurazione.getLingua());
            stmt.setBoolean(3, configurazione.isNotificheEmail());
            stmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(5, configurazione.getId());
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Errore nell'aggiornamento delle configurazioni: " + e.getMessage(), e);
        }
    }
}