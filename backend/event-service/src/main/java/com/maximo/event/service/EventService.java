package com.maximo.event.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.maximo.shared.domain.Event;
import com.maximo.shared.dto.EventDTO;
import com.maximo.event.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.UUID;

/**
 * Service: EventService
 * Orquestación de eventos - persistencia y publicación
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EventService {

    private final EventRepository eventRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final EventValidator eventValidator;
    private final ObjectMapper objectMapper;

    /**
     * Crear nuevo evento desde ESP32
     * 1. Validar esquema JSON
     * 2. Generar eventId si no existe
     * 3. Persistir en BD
     * 4. Publicar evento interno
     * 5. Retornar respuesta
     */
    public Event createEvent(EventDTO eventDTO) {
        log.info("Creating event from device: {}", eventDTO.getDeviceId());

        // Validar
        eventValidator.validate(eventDTO);

        if (eventDTO.getEventId() != null && !eventDTO.getEventId().isBlank()) {
            var existing = eventRepository.findById(eventDTO.getEventId());
            if (existing.isPresent()) {
                Event saved = existing.get();
                if (!saved.getDeviceId().equals(eventDTO.getDeviceId())
                    || !saved.getEventType().equals(eventDTO.getEventType())) {
                    throw new IllegalArgumentException("eventId already exists with different event data");
                }
                log.info("Idempotent event replay accepted: {}", saved.getEventId());
                return saved;
            }
        }

        // Generar ID si no existe
        String eventId = eventDTO.getEventId() != null 
            ? eventDTO.getEventId()
            : generateEventId();

        // Convertir DTO a Entity
        Event event = Event.builder()
            .eventId(eventId)
            .deviceId(eventDTO.getDeviceId())
            .eventType(eventDTO.getEventType())
            .payload(toJsonString(eventDTO.getPayload()))
            .metadata(toJsonString(eventDTO.getMetadata()))
            .createdAt(eventDTO.getTimestamp() != null 
                ? eventDTO.getTimestamp() 
                : Instant.now())
            .build();

        // Guardar en BD
        Event savedEvent = eventRepository.save(event);
        log.info("Event persisted: {}", savedEvent.getEventId());

        // Publicar evento interno para otros servicios
        publishEventCreated(savedEvent);

        return savedEvent;
    }

    /**
     * Obtener eventos de un dispositivo
     */
    @Transactional(readOnly = true)
    public Page<Event> getEventsByDevice(String deviceId, Pageable pageable) {
        log.debug("Fetching events for device: {}", deviceId);
        return eventRepository.findByDeviceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            deviceId, 
            pageable
        );
    }

    /**
     * Obtener eventos por tipo en rango
     */
    @Transactional(readOnly = true)
    public Page<Event> getEventsByTypeAndDateRange(
        String eventType,
        Instant startTime,
        Instant endTime,
        Pageable pageable
    ) {
        log.debug("Fetching events type: {} from {} to {}", 
            eventType, startTime, endTime);
        return eventRepository.findByEventTypeAndCreatedAtBetweenAndDeletedAtIsNullOrderByCreatedAtDesc(
            eventType,
            startTime,
            endTime,
            pageable
        );
    }

    /**
     * Obtener evento específico
     */
    @Transactional(readOnly = true)
    public Event getEvent(String eventId) {
        return eventRepository.findById(eventId)
            .orElseThrow(() -> new EventNotFoundException(eventId));
    }

    /**
     * Generar ID único para evento
     * Formato: evt_timestamp_random
     */
    private String generateEventId() {
        long timestamp = System.currentTimeMillis();
        String random = UUID.randomUUID().toString().substring(0, 8);
        return String.format("evt_%d_%s", timestamp, random);
    }

    /**
     * Convertir objeto a JSON string
     */
    private String toJsonString(Object obj) {
        if (obj == null) return null;
        if (obj instanceof String) return (String) obj;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("payload/metadata no se pudo serializar como JSON valido", ex);
        }
    }

    /**
     * Publicar evento interno para otros servicios
     */
    private void publishEventCreated(Event event) {
        // Los listeners en Automation Service se activarán
        eventPublisher.publishEvent(
            new EventCreatedEvent(this, event)
        );
    }

    /**
     * Excepción custom
     */
    public static class EventNotFoundException extends RuntimeException {
        public EventNotFoundException(String eventId) {
            super("Event not found: " + eventId);
        }
    }

    /**
     * Domain Event
     */
    public record EventCreatedEvent(Object source, Event event) {}
}
