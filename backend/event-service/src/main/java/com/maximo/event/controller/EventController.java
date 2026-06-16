package com.maximo.event.controller;

import com.maximo.shared.domain.Event;
import com.maximo.shared.dto.EventDTO;
import com.maximo.event.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller: EventController
 * 
 * Endpoints:
 * - POST /api/v1/events - Crear evento (desde ESP32)
 * - GET /api/v1/events - Listar eventos con filtros
 * - GET /api/v1/events/{eventId} - Obtener evento específico
 */
@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Events", description = "Event management")
public class EventController {

    private final EventService eventService;

    /**
     * POST /api/v1/events
     * Crear nuevo evento desde ESP32
     */
    @PostMapping
    @Operation(summary = "Create event", description = "Create a new event from IoT device")
    public ResponseEntity<EventResponse> createEvent(
        @Valid @RequestBody EventDTO eventDTO
    ) {
        log.info("POST /api/v1/events - deviceId: {}, eventType: {}", 
            eventDTO.getDeviceId(), eventDTO.getEventType());

        Event savedEvent = eventService.createEvent(eventDTO);

        EventResponse response = EventResponse.builder()
            .eventId(savedEvent.getEventId())
            .deviceId(savedEvent.getDeviceId())
            .eventType(savedEvent.getEventType())
            .createdAt(savedEvent.getCreatedAt())
            .status("processed")
            .build();

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

    /**
     * GET /api/v1/events
     * Listar eventos con filtros opcionales
     */
    @GetMapping
    @Operation(summary = "List events", description = "Get events with optional filters")
    public ResponseEntity<Page<EventDTO>> listEvents(
        @RequestParam(required = false) String deviceId,
        @RequestParam(required = false) String eventType,
        @RequestParam(required = false) 
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        Instant startTime,
        @RequestParam(required = false) 
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        Instant endTime,
        Pageable pageable
    ) {
        log.debug("GET /api/v1/events - deviceId: {}, eventType: {}", deviceId, eventType);

        Page<Event> eventsPage;

        if (deviceId != null) {
            eventsPage = eventService.getEventsByDevice(deviceId, pageable);
        } else if (eventType != null && startTime != null && endTime != null) {
            eventsPage = eventService.getEventsByTypeAndDateRange(
                eventType, startTime, endTime, pageable);
        } else {
            // Sin filtros específicos
            throw new IllegalArgumentException(
                "Debe proporcionar deviceId o (eventType + startTime + endTime)");
        }

        Page<EventDTO> result = eventsPage.map(this::entityToDTO);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/v1/events/{eventId}
     * Obtener evento específico
     */
    @GetMapping("/{eventId}")
    @Operation(summary = "Get event", description = "Get a specific event by ID")
    public ResponseEntity<EventDTO> getEvent(
        @PathVariable String eventId
    ) {
        log.debug("GET /api/v1/events/{} ", eventId);

        Event event = eventService.getEvent(eventId);
        return ResponseEntity.ok(entityToDTO(event));
    }

    /**
     * Convertir Entity a DTO
     */
    private EventDTO entityToDTO(Event event) {
        return EventDTO.builder()
            .eventId(event.getEventId())
            .deviceId(event.getDeviceId())
            .eventType(event.getEventType())
            .payload(event.getPayload()) // JSON string
            .metadata(event.getMetadata())
            .createdAt(event.getCreatedAt())
            .processedAt(event.getProcessedAt())
            .build();
    }

    /**
     * Response DTO para create
     */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    @lombok.Builder
    public static class EventResponse {
        private String eventId;
        private String deviceId;
        private String eventType;
        private Instant createdAt;
        private String status;
    }
}
