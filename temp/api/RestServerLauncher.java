package com.bancaapple.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Launcher per il server REST API che si integra con l'applicazione JavaFX esistente
 * Nota: Questo launcher deve essere avviato separatamente dall'applicazione JavaFX principale
 * ma condivide lo stesso database e le stesse entità
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.bancaapple.api", "com.bancaapple.config", "com.bancaapple.dao"})
public class RestServerLauncher {
    
    private static final int DEFAULT_PORT = 8080;
    
    public static void main(String[] args) {
        // Imposta la porta per il server REST
        System.setProperty("server.port", String.valueOf(DEFAULT_PORT));
        
        // Avvia il server Spring Boot
        SpringApplication.run(RestServerLauncher.class, args);
        
        System.out.println("🌐 API REST Server avviato sulla porta " + DEFAULT_PORT);
        System.out.println("📱 Endpoint disponibili:");
        System.out.println("   - GET    /api/conti");
        System.out.println("   - GET    /api/conti/{id}");
        System.out.println("   - GET    /api/transazioni");
        System.out.println("   - GET    /api/transazioni/{id}");
        System.out.println("   - POST   /api/transazioni");
        System.out.println("   - GET    /api/notifiche");
        System.out.println("   - POST   /api/auth/login");
        System.out.println("   - POST   /api/auth/register");
    }
}