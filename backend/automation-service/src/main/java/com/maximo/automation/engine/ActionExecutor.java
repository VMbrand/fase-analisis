package com.maximo.automation.engine;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import com.maximo.shared.domain.Event;

/**
 * ActionExecutor
 * 
 * Ejecuta acciones según su tipo:
 * - relay_control: Control de relays GPIO
 * - gpio_control: Control de GPIO directo
 * - ai_query: Llamada a AI Service
 * - notification: Enviar notificación
 * - webhook: Llamar webhook externo
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ActionExecutor {

    private final WebClient.Builder webClientBuilder;

    /**
     * Ejecutar acción
     */
    public String execute(String actionType, JsonNode actionNode, Event event) {
        log.info("Executing action type: {} for event: {}", actionType, event.getEventId());

        return switch (actionType) {
            case "relay_control" -> executeRelayControl(actionNode, event);
            case "gpio_control" -> executeGpioControl(actionNode, event);
            case "ai_query" -> executeAiQuery(actionNode, event);
            case "notification" -> sendNotification(actionNode, event);
            case "webhook" -> callWebhook(actionNode, event);
            case "log" -> logAction(actionNode, event);
            default -> throw new IllegalArgumentException("Unknown action type: " + actionType);
        };
    }

    /**
     * Acción: Control de relays (GPIO)
     * 
     * Estructura:
     * {
     *   "type": "relay_control",
     *   "deviceId": "relay_01",
     *   "pin": 25,
     *   "state": "on",
     *   "duration": 5000  // ms, opcional
     * }
     */
    private String executeRelayControl(JsonNode actionNode, Event event) {
        String deviceId = actionNode.path("deviceId").asText();
        String state = actionNode.path("state").asText();
        int duration = actionNode.path("duration").asInt(0);

        log.info("Relay control - device: {}, state: {}, duration: {}ms", 
            deviceId, state, duration);

        // En MVP#1: solo log
        // En MVP#2: implementar comunicación real con ESP32 (MQTT o HTTP)
        
        return String.format("Relay %s set to %s for %dms", deviceId, state, duration);
    }

    /**
     * Acción: Control directo de GPIO
     */
    private String executeGpioControl(JsonNode actionNode, Event event) {
        int pin = actionNode.path("pin").asInt();
        String mode = actionNode.path("mode").asText();

        log.info("GPIO control - pin: {}, mode: {}", pin, mode);

        return String.format("GPIO pin %d set to %s", pin, mode);
    }

    /**
     * Acción: Llamar a AI Service
     * 
     * Estructura:
     * {
     *   "type": "ai_query",
     *   "model": "gpt-4",
     *   "prompt": "Analiza este evento: {event.payload}",
     *   "temperature": 0.7,
     *   "store_result": true
     * }
     */
    private String executeAiQuery(JsonNode actionNode, Event event) {
        String model = actionNode.path("model").asText("gpt-4");
        String prompt = actionNode.path("prompt").asText();
        boolean storeResult = actionNode.path("store_result").asBoolean(false);

        log.info("AI query - model: {}, prompt: {}", model, prompt);

        // TODO: Implementar en MVP#3
        // 1. Substituir variables en prompt ({event.payload}, etc)
        // 2. Llamar a AI Service
        // 3. Procesar respuesta
        // 4. Opcionalmente guardar resultado

        return String.format("AI query queued with model %s", model);
    }

    /**
     * Acción: Enviar notificación
     */
    private String sendNotification(JsonNode actionNode, Event event) {
        String channel = actionNode.path("channel").asText("log");
        String message = actionNode.path("message").asText();

        log.info("Notification - channel: {}, message: {}", channel, message);

        // TODO: Implementar en MVP#2
        // - email
        // - sms
        // - push notification
        // - webhook

        return String.format("Notification sent to %s", channel);
    }

    /**
     * Acción: Llamar webhook externo
     */
    private String callWebhook(JsonNode actionNode, Event event) {
        String url = actionNode.path("url").asText();
        String method = actionNode.path("method").asText("POST");

        log.info("Webhook - url: {}, method: {}", url, method);

        // TODO: Implementar en MVP#2
        return String.format("Webhook called: %s", url);
    }

    /**
     * Acción: Log (útil para debugging)
     */
    private String logAction(JsonNode actionNode, Event event) {
        String message = actionNode.path("message").asText();
        String level = actionNode.path("level").asText("INFO");

        log.info("[{}] {}", level, message);

        return String.format("Logged: %s", message);
    }
}
