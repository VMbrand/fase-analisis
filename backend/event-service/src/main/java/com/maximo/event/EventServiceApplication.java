package com.maximo.event;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Event Service Application
 * 
 * Responsabilidades:
 * - Recibir eventos JSON desde ESP32
 * - Validar esquema JSON
 * - Persistir eventos en BD (Event Sourcing)
 * - Exponer API REST para consultar eventos
 * - Publicar eventos internos para otros microservicios
 * - WebSocket broadcasting de eventos en tiempo real
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.maximo.event", "com.maximo.shared"})
@EntityScan(basePackages = {"com.maximo.shared.domain"})
@EnableJpaRepositories(basePackages = {"com.maximo.event.repository", "com.maximo.shared"})
public class EventServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventServiceApplication.class, args);
    }
}
