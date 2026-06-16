package com.maximo.shared.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

/**
 * DTO: EventDTO
 * Contrato JSON para crear/leer eventos
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventDTO {

    @JsonProperty("eventId")
    private String eventId;

    @JsonProperty("deviceId")
    private String deviceId;

    @JsonProperty("deviceType")
    private String deviceType;

    @JsonProperty("eventType")
    private String eventType;

    @JsonProperty("payload")
    private Object payload;

    @JsonProperty("metadata")
    private Object metadata;

    @JsonProperty("timestamp")
    private Instant timestamp;

    @JsonProperty("source")
    private String source;

    @JsonProperty("createdAt")
    private Instant createdAt;

    @JsonProperty("processedAt")
    private Instant processedAt;
}
