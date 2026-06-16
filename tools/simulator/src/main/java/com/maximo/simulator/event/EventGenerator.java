package com.maximo.simulator.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * EventGenerator
 * 
 * Genera eventos simulados de diferentes tipos sin depender del hardware
 * Cada tipo de evento tiene su propia lógica de generación
 */
public class EventGenerator {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Generar evento de clap (aplauso)
     */
    public static SimulatedEvent generateClapEvent(String deviceId) {
        double confidence = 0.7 + Math.random() * 0.3;  // 0.7 - 1.0
        double frequency = 400 + Math.random() * 200;   // 400 - 600 Hz
        double amplitude = 0.6 + Math.random() * 0.4;   // 0.6 - 1.0

        Map<String, Object> payload = new HashMap<>();
        payload.put("confidence", confidence);
        payload.put("frequency", frequency);
        payload.put("amplitude", amplitude);
        payload.put("patternDetected", "single_clap");

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("location", "living_room");
        metadata.put("batteryLevel", 85 + (int) (Math.random() * 15));
        metadata.put("signalStrength", -45 - (int) (Math.random() * 30));

        return SimulatedEvent.builder()
            .eventId("evt_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8))
            .deviceId(deviceId)
            .deviceType("clap_detector")
            .eventType("sound.clap_detected")
            .payload(serializeMap(payload))
            .metadata(serializeMap(metadata))
            .timestamp(Instant.now().toString())
            .source("simulator_clap_generator")
            .build();
    }

    /**
     * Generar evento de movimiento
     */
    public static SimulatedEvent generateMotionEvent(String deviceId) {
        double motionIndex = 0.5 + Math.random() * 0.5;  // 0.5 - 1.0
        boolean isMoving = Math.random() > 0.3;

        Map<String, Object> payload = new HashMap<>();
        payload.put("motionDetected", isMoving);
        payload.put("motionIndex", motionIndex);
        payload.put("durationMs", (int) (100 + Math.random() * 5000));

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("location", "bedroom");
        metadata.put("sensitivity", "medium");

        return SimulatedEvent.builder()
            .eventId("evt_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8))
            .deviceId(deviceId)
            .deviceType("motion_sensor")
            .eventType("motion.detected")
            .payload(serializeMap(payload))
            .metadata(serializeMap(metadata))
            .timestamp(Instant.now().toString())
            .source("simulator_motion_generator")
            .build();
    }

    /**
     * Generar evento de temperatura
     */
    public static SimulatedEvent generateTemperatureEvent(String deviceId) {
        double temperature = 15 + Math.random() * 30;  // 15 - 45 °C
        double humidity = 30 + Math.random() * 50;     // 30 - 80 %

        Map<String, Object> payload = new HashMap<>();
        payload.put("temperature", String.format("%.1f", temperature));
        payload.put("humidity", String.format("%.1f", humidity));
        payload.put("unit", "celsius");

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("location", "kitchen");
        metadata.put("sensorType", "DHT22");

        return SimulatedEvent.builder()
            .eventId("evt_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8))
            .deviceId(deviceId)
            .deviceType("temp_sensor")
            .eventType("temperature.changed")
            .payload(serializeMap(payload))
            .metadata(serializeMap(metadata))
            .timestamp(Instant.now().toString())
            .source("simulator_temp_generator")
            .build();
    }

    /**
     * Generar evento de botón presionado
     */
    public static SimulatedEvent generateButtonEvent(String deviceId) {
        long pressDurationMs = (long) (100 + Math.random() * 5000);
        String pressType = pressDurationMs > 1000 ? "long_press" : "short_press";

        Map<String, Object> payload = new HashMap<>();
        payload.put("button", "btn1");
        payload.put("pressType", pressType);
        payload.put("durationMs", pressDurationMs);

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("location", "entrance");

        return SimulatedEvent.builder()
            .eventId("evt_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8))
            .deviceId(deviceId)
            .deviceType("button_controller")
            .eventType("button.pressed")
            .payload(serializeMap(payload))
            .metadata(serializeMap(metadata))
            .timestamp(Instant.now().toString())
            .source("simulator_button_generator")
            .build();
    }

    /**
     * Generar evento personalizado
     */
    public static SimulatedEvent generateCustomEvent(String deviceId, String eventType, Map<String, Object> payload) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("location", "unknown");
        metadata.put("source", "simulator");

        return SimulatedEvent.builder()
            .eventId("evt_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8))
            .deviceId(deviceId)
            .deviceType("custom")
            .eventType(eventType)
            .payload(serializeMap(payload))
            .metadata(serializeMap(metadata))
            .timestamp(Instant.now().toString())
            .source("simulator_custom_generator")
            .build();
    }

    /**
     * Serializar Map a JSON string
     */
    private static String serializeMap(Map<String, Object> map) {
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception ex) {
            return "{}";
        }
    }

    /**
     * DTO: SimulatedEvent
     * Representa un evento simulado listo para enviar al backend
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SimulatedEvent {
        private String eventId;
        private String deviceId;
        private String deviceType;
        private String eventType;
        private String payload;
        private String metadata;
        private String timestamp;
        private String source;
    }
}
