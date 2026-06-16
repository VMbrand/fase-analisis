package com.maximo.simulator.client;

import com.maximo.simulator.event.EventGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * EventClient
 * 
 * Envía eventos simulados al backend Event Service
 * Simula cómo lo haría un dispositivo real (ESP32, smartphone, etc)
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EventClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${simulator.backend-url:http://localhost:8080}")
    private String backendUrl;

    @Value("${simulator.api-key:}")
    private String apiKey;

    /**
     * Enviar evento al backend
     */
    public void sendEvent(EventGenerator.SimulatedEvent event) {
        log.info("Sending simulated event: {} (type: {})", 
            event.getEventId(), event.getEventType());

        webClientBuilder.build()
            .post()
            .uri(backendUrl + "/api/v1/events")
            .header("Content-Type", "application/json")
            .headers(headers -> addAuthorization(headers))
            .bodyValue(convertEventToMap(event))
            .retrieve()
            .toBodilessEntity()
            .subscribe(
                response -> log.info("Event sent successfully: {}", event.getEventId()),
                error -> log.error("Error sending event: {}", error.getMessage())
            );
    }

    /**
     * Enviar evento de forma síncrona
     */
    public Mono<String> sendEventSync(EventGenerator.SimulatedEvent event) {
        log.info("Sending event (sync): {}", event.getEventId());

        return webClientBuilder.build()
            .post()
            .uri(backendUrl + "/api/v1/events")
            .header("Content-Type", "application/json")
            .headers(headers -> addAuthorization(headers))
            .bodyValue(convertEventToMap(event))
            .retrieve()
            .bodyToMono(String.class)
            .doOnSuccess(response -> log.info("Event sent: {}", event.getEventId()))
            .doOnError(error -> log.error("Error sending event: {}", error.getMessage()));
    }

    /**
     * Registrar heartbeat del dispositivo
     */
    public void recordHeartbeat(String deviceId) {
        log.debug("Recording heartbeat for device: {}", deviceId);

        webClientBuilder.build()
            .post()
            .uri(backendUrl + "/api/v1/devices/" + deviceId + "/heartbeat")
            .headers(headers -> addAuthorization(headers))
            .retrieve()
            .toBodilessEntity()
            .subscribe(
                response -> log.debug("Heartbeat recorded: {}", deviceId),
                error -> log.warn("Error recording heartbeat: {}", error.getMessage())
            );
    }

    /**
     * Registrar actividad del dispositivo
     */
    public void recordActivity(String deviceId) {
        log.debug("Recording activity for device: {}", deviceId);

        webClientBuilder.build()
            .post()
            .uri(backendUrl + "/api/v1/devices/" + deviceId + "/activity")
            .headers(headers -> addAuthorization(headers))
            .retrieve()
            .toBodilessEntity()
            .subscribe(
                response -> log.debug("Activity recorded: {}", deviceId),
                error -> log.warn("Error recording activity: {}", error.getMessage())
            );
    }

    /**
     * Registrar dispositivo en el backend
     */
    public Mono<String> registerDevice(String deviceId, String deviceType, String location) {
        log.info("Registering simulated device: {} (type: {})", deviceId, deviceType);

        Map<String, Object> deviceData = Map.of(
            "deviceId", deviceId,
            "name", "Simulated " + deviceType + " #" + deviceId.substring(deviceId.length() - 3),
            "deviceType", deviceType,
            "location", location,
            "firmwareVersion", "simulator_v1.0"
        );

        return webClientBuilder.build()
            .post()
            .uri(backendUrl + "/api/v1/devices")
            .header("Content-Type", "application/json")
            .headers(headers -> addAuthorization(headers))
            .bodyValue(deviceData)
            .retrieve()
            .bodyToMono(String.class)
            .doOnSuccess(response -> log.info("Device registered: {}", deviceId))
            .doOnError(error -> log.error("Error registering device: {}", error.getMessage()));
    }

    /**
     * Convertir SimulatedEvent a Map para JSON
     */
    private Map<String, Object> convertEventToMap(EventGenerator.SimulatedEvent event) {
        return Map.of(
            "eventId", event.getEventId(),
            "deviceId", event.getDeviceId(),
            "deviceType", event.getDeviceType(),
            "eventType", event.getEventType(),
            "payload", event.getPayload(),
            "metadata", event.getMetadata(),
            "timestamp", event.getTimestamp(),
            "source", event.getSource()
        );
    }

    private void addAuthorization(org.springframework.http.HttpHeaders headers) {
        if (apiKey != null && !apiKey.isBlank()) {
            headers.setBearerAuth(apiKey);
        }
    }
}
