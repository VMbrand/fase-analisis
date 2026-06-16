package com.cognitaria.maximo.core.learning.application.usecase;

public interface EventEvidencePort {
    long count(String deviceId, String eventType);
}
