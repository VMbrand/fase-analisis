package com.maximo.automation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Automation Service Application
 * 
 * Responsabilidades:
 * - Escuchar eventos desde Event Service
 * - Evaluar reglas de automatización contra eventos
 * - Ejecutar acciones (GPIO, llamadas IA, etc)
 * - Persistir historial de ejecuciones
 * - Exponer API REST para gestionar reglas
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.maximo.automation", "com.maximo.shared"})
@EnableJpaRepositories(basePackages = {"com.maximo.automation.repository", "com.maximo.shared"})
@EnableAsync
public class AutomationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutomationServiceApplication.class, args);
    }
}
