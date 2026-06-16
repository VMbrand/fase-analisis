package com.cognitaria.maximo.core.learning.application.usecase;

public interface EventLearningRecorder {
    void recordEvent(String deviceId, String eventType);
}
