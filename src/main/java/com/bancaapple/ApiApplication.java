package com.bancaapple;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Applicazione REST API per il sistema bancario
 * Questa classe serve come punto di ingresso per il server REST
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.bancaapple", "com.bancaapple.api"})
public class ApiApplication {

    /**
     * Metodo main che avvia l'applicazione Spring Boot
     * @param args argomenti da linea di comando
     */
    public static void main(String[] args) {
        SpringApplication.run(ApiApplication.class, args);
    }
}