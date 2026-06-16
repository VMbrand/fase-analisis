package com.jarvis.aigateway.learning;

import com.jarvis.aigateway.service.BackendHttpClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@RequiredArgsConstructor
public class LearningService {
    private final BackendHttpClient backendHttpClient;
    private final List<Map<String, Object>> feedbackMemory = new CopyOnWriteArrayList<>();

    public Map<String, Object> patterns() {
        try {
            Map<String, Object> recent = backendHttpClient.getLastEvents(Map.of("deviceId", "esp32_01", "limit", 50));
            List<Map<String, Object>> events = castList(recent.get("events"));
            Map<String, Integer> byType = new LinkedHashMap<>();
            Map<String, Integer> byDevice = new LinkedHashMap<>();

            for (Map<String, Object> event : events) {
                increment(byType, String.valueOf(event.getOrDefault("eventType", "unknown")));
                increment(byDevice, String.valueOf(event.getOrDefault("deviceId", "unknown")));
            }

            String state = events.size() < 5 ? "insufficient_data" : "pattern_detected";
            return Map.of(
                "mode", "heuristic",
                "state", state,
                "sampleSize", events.size(),
                "patterns", List.of(
                    Map.of("name", "events_by_type", "counts", byType, "explainable", true),
                    Map.of("name", "events_by_device", "counts", byDevice, "explainable", true)
                ),
                "generatedAt", Instant.now().toString()
            );
        } catch (Exception ex) {
            return Map.of(
                "mode", "failed",
                "state", "collecting_data",
                "patterns", List.of(),
                "error", ex.getMessage(),
                "generatedAt", Instant.now().toString()
            );
        }
    }

    public Map<String, Object> suggestions() {
        Map<String, Object> patternResult = patterns();
        List<Map<String, Object>> suggestions = new ArrayList<>();
        Object sample = patternResult.get("sampleSize");
        int sampleSize = sample instanceof Number number ? number.intValue() : 0;

        if (sampleSize >= 5) {
            suggestions.add(Map.of(
                "id", "sug_review_repeated_events",
                "title", "Revisar eventos repetidos",
                "status", "pending",
                "risk", "low",
                "explanation", "Hay suficientes eventos recientes para empezar a proponer reglas basadas en frecuencia.",
                "action", "Crear una regla en dry-run y pedir aprobacion humana antes de activarla."
            ));
        }

        return Map.of(
            "mode", "heuristic",
            "state", suggestions.isEmpty() ? "insufficient_data" : "suggestion_pending",
            "suggestions", suggestions,
            "feedbackCount", feedbackMemory.size(),
            "generatedAt", Instant.now().toString()
        );
    }

    public Map<String, Object> recordFeedback(Map<String, Object> feedback) {
        Map<String, Object> record = new LinkedHashMap<>(feedback == null ? Map.of() : feedback);
        record.put("recordedAt", Instant.now().toString());
        record.put("mode", "in-memory");
        feedbackMemory.add(record);
        return Map.of(
            "accepted", true,
            "mode", "in-memory",
            "record", record,
            "count", feedbackMemory.size()
        );
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> castList(Object value) {
        if (value instanceof List<?> list) {
            return (List<Map<String, Object>>) list;
        }
        return List.of();
    }

    private void increment(Map<String, Integer> map, String key) {
        map.put(key, map.getOrDefault(key, 0) + 1);
    }
}
