package com.bancaapple.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * Configurazione per il server REST API
 * Include CORS e altre configurazioni necessarie
 */
@Configuration
public class ApiConfig {
    
    /**
     * Configurazione CORS per consentire richieste da client web/mobile
     */
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        
        // Consenti credenziali
        config.setAllowCredentials(true);
        
        // Consenti origini specifiche (in produzione limitare alle app ufficiali)
        config.addAllowedOrigin("*");
        
        // Consenti tutti gli header
        config.addAllowedHeader("*");
        
        // Consenti tutti i metodi (GET, POST, PUT, DELETE, ecc.)
        config.addAllowedMethod("*");
        
        source.registerCorsConfiguration("/api/**", config);
        
        return new CorsFilter(source);
    }
}