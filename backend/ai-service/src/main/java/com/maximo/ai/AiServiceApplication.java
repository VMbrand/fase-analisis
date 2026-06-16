package com.maximo.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * AI Service Application
 * 
 * Responsabilidades:
 * - Proxy para OpenAI API
 * - Proxy para Google Gemini API
 * - Soporte para Ollama local
 * - Caché de respuestas
 * - Rate limiting
 * - Manejo de errores y fallbacks
 * 
 * En MVP#1: Estructura y endpoints básicos
 * En MVP#3: Integración real con APIs
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.maximo.ai", "com.maximo.shared"})
@EnableJpaRepositories(basePackages = {"com.maximo.ai.repository", "com.maximo.shared"})
public class AiServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiServiceApplication.class, args);
    }
}
