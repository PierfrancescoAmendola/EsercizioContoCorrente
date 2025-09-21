package com.bancaapple.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.stream.Collectors;

/**
 * Configurazione del database H2 per il sistema bancario.
 * Gestisce connessioni e inizializzazione dello schema.
 * 
 * Design Pattern: Singleton per gestione connessione database
 */
public class DatabaseConfig {
    private static final String DB_URL = "jdbc:h2:file:./data/bancaapple;AUTO_SERVER=TRUE;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";
    
    private static DatabaseConfig instance;
    private Connection connection;
    
    private DatabaseConfig() {
        initializeDatabase();
    }
    
    /**
     * Ottiene l'istanza singleton del DatabaseConfig
     */
    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }
    
    /**
     * Ottiene una connessione al database
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        }
        return connection;
    }
    
    /**
     * Inizializza il database con lo schema e i dati di esempio
     */
    private void initializeDatabase() {
        try {
            // Carica il driver H2
            Class.forName("org.h2.Driver");
            
            // Crea connessione
            connection = getConnection();
            
            // Legge e esegue lo schema SQL
            String schema = loadSchemaFromResource();
            executeSchema(schema);
            
            System.out.println("✅ Database inizializzato correttamente");
            
        } catch (Exception e) {
            System.err.println("❌ Errore nell'inizializzazione del database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Carica lo schema SQL dal file delle risorse
     */
    private String loadSchemaFromResource() throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                    getClass().getClassLoader().getResourceAsStream("db/schema.sql")
                )
        )) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }
    
    /**
     * Esegue lo schema SQL sul database
     */
    private void executeSchema(String schema) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            // Divide lo schema in singoli statement
            String[] statements = schema.split(";");
            
            for (String sql : statements) {
                String trimmedSql = sql.trim();
                if (!trimmedSql.isEmpty() && !trimmedSql.startsWith("--")) {
                    statement.execute(trimmedSql);
                }
            }
        }
    }
    
    /**
     * Chiude la connessione al database
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Errore nella chiusura della connessione: " + e.getMessage());
        }
    }
    
    /**
     * Test della connessione al database
     */
    public boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}