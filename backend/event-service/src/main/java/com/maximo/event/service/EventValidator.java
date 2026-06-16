package com.maximo.event.service;

import com.maximo.shared.dto.EventDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Validador de eventos
 * Valida el contrato JSON antes de persistencia
 */
@Component
@Slf4j
public class EventValidator {

    /**
     * Validar evento
     */
    public void validate(EventDTO eventDTO) {
        // Campos requeridos
        if (eventDTO.getDeviceId() == null || eventDTO.getDeviceId().isEmpty()) {
            throw new ValidationException("deviceId es requerido");
        }

        if (eventDTO.getEventType() == null || eventDTO.getEventType().isEmpty()) {
            throw new ValidationException("eventType es requerido");
        }

        if (eventDTO.getPayload() == null) {
            throw new ValidationException("payload es requerido");
        }

        // Validar formato de eventType (debe ser: category.action)
        if (!eventDTO.getEventType().matches("^[a-z]+\\.[a-z_]+$")) {
            throw new ValidationException(
                "eventType debe seguir formato: 'category.action' (ej: sound.clap_detected)"
            );
        }

        // Validar deviceId (solo alphanuméricas y _)
        if (!eventDTO.getDeviceId().matches("^[a-z0-9_]{1,32}$")) {
            throw new ValidationException(
                "deviceId debe contener solo letras, números y guiones bajos (máx 32 caracteres)"
            );
        }

        log.debug("Event validation passed for device: {}", eventDTO.getDeviceId());
    }

    /**
     * Excepción de validación
     */
    public static class ValidationException extends RuntimeException {
        public ValidationException(String message) {
            super(message);
        }
    }
}
