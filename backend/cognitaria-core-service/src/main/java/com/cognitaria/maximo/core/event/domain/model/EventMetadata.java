package com.cognitaria.maximo.core.event.domain.model;

public record EventMetadata(String correlationId, String firmwareVersion, String rawJson) {
}
