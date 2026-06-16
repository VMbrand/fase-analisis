package com.cognitaria.maximo.core.learning.application.usecase;

import java.math.BigDecimal;
import java.time.Instant;

public interface PilotLearningRecorder {
    void recordPilotMetric(Long metricId, Long pilotId, String metricName, BigDecimal value, String unit, Instant measuredAt);
}
