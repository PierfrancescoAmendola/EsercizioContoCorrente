package com.bancaapple;

import com.bancaapple.gui.LoginView;
import com.bancaapple.config.DatabaseConfig;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Applicazione principale del Sistema Bancario Apple Style
 */
public class BancaAppleApplication extends Application {
    
    public static void main(String[] args) {
        // Inizializza il database all'avvio
        try {
            DatabaseConfig.getInstance();
            System.out.println("🍎 Banca Apple - Sistema avviato correttamente");
        } catch (Exception e) {
            System.err.println("❌ Errore nell'inizializzazione del database: " + e.getMessage());
            e.printStackTrace();
        }
        
        launch(args);
    }
    
    @Override
    public void start(Stage primaryStage) throws Exception {
        // Configurazione della finestra principale
        primaryStage.setTitle("🍎 Banca Apple - Sistema Bancario");
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.setMaximized(false);
        primaryStage.setResizable(true);
        
        // Imposta l'icona dell'applicazione
        try {
            // primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/images/apple-icon.png")));
        } catch (Exception e) {
            System.out.println("Icona non trovata, usando icona di default");
        }
        
        // Crea e mostra la schermata di login
        LoginView loginView = new LoginView(primaryStage);
        Scene scene = loginView.createScene();
        
        // Applica lo stile CSS
        scene.getStylesheets().add(getClass().getResource("/css/apple-style.css").toExternalForm());
        
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Centra la finestra sullo schermo
        primaryStage.centerOnScreen();
        
        System.out.println("🚀 Interfaccia grafica avviata");
    }
    
    @Override
    public void stop() throws Exception {
        // Cleanup quando l'applicazione viene chiusa
        try {
            DatabaseConfig.getInstance().closeConnection();
            System.out.println("👋 Applicazione chiusa correttamente");
        } catch (Exception e) {
            System.err.println("Errore nella chiusura: " + e.getMessage());
        }
        
        super.stop();
    }
}
