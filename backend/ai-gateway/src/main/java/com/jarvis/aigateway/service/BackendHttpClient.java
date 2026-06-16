package com.jarvis.aigateway.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class BackendHttpClient {
    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;

    @Value("${jarvis.backend.event-service-url:http://localhost:8082}")
    private String eventServiceUrl;

    @Value("${jarvis.backend.device-service-url:http://localhost:8081}")
    private String deviceServiceUrl;

    @Value("${jarvis.backend.automation-service-url:http://localhost:8083}")
    private String automationServiceUrl;

    @Value("${jarvis.backend.ai-service-url:http://localhost:8085}")
    private String aiServiceUrl;

    @Value("${jarvis.backend.timeout-ms:3000}")
    private long timeoutMs;

    public Map<String, Object> systemStatus() {
        Map<String, Object> services = new LinkedHashMap<>();
        services.put("aiGateway", Map.of("status", "UP", "mode", "real", "url", "local"));
        services.put("eventService", health(eventServiceUrl, "/actuator/health"));
        services.put("deviceService", health(deviceServiceUrl, "/actuator/health"));
        services.put("automationService", health(automationServiceUrl, "/actuator/health"));
        services.put("aiService", health(aiServiceUrl, "/api/v1/ai/health"));

        boolean degraded = services.values().stream()
            .filter(Map.class::isInstance)
            .map(Map.class::cast)
            .anyMatch(status -> !"UP".equals(status.get("status")));

        return Map.of(
            "overall", degraded ? "DEGRADED" : "OPERATIONAL",
            "mode", "real-health-checks",
            "services", services
        );
    }

    public Map<String, Object> getLastEvents(Map<String, Object> arguments) {
        String deviceId = stringArg(arguments, "deviceId", "esp32_01");
        int limit = intArg(arguments, "limit", 10);
        String uri = "/api/v1/events?deviceId=%s&page=0&size=%d&sort=createdAt,desc"
            .formatted(encode(deviceId), clamp(limit, 1, 50));

        JsonNode page = get(eventServiceUrl, uri);
        List<Map<String, Object>> events = toEventList(page);

        return Map.of(
            "mode", "real",
            "deviceId", deviceId,
            "count", events.size(),
            "events", events,
            "source", eventServiceUrl + uri
        );
    }

    public Map<String, Object> getLatestSensorEvent(String eventType, String valueField, Map<String, Object> arguments) {
        Instant end = Instant.now().plus(5, ChronoUnit.MINUTES);
        Instant start = end.minus(30, ChronoUnit.DAYS);
        String uri = "/api/v1/events?eventType=%s&startTime=%s&endTime=%s&page=0&size=1&sort=createdAt,desc"
            .formatted(encode(eventType), encode(start.toString()), encode(end.toString()));

        JsonNode page = get(eventServiceUrl, uri);
        List<Map<String, Object>> events = toEventList(page);
        if (events.isEmpty()) {
            return Map.of(
                "mode", "real",
                "status", "NO_DATA",
                "eventType", eventType,
                "message", "No hay eventos reales recientes para este sensor.",
                "source", eventServiceUrl + uri
            );
        }

        Map<String, Object> event = events.get(0);
        Object payload = event.get("payload");
        Object value = extractPayloadValue(payload, valueField);

        return Map.of(
            "mode", "real",
            "status", value == null ? "NO_VALUE" : "OK",
            "eventType", eventType,
            "field", valueField,
            "value", value == null ? "" : value,
            "unit", extractPayloadValue(payload, "unit"),
            "event", event,
            "source", eventServiceUrl + uri
        );
    }

    public Map<String, Object> getDevices() {
        JsonNode response = get(deviceServiceUrl, "/api/v1/devices");
        return Map.of(
            "mode", "real",
            "count", response.isArray() ? response.size() : 0,
            "devices", objectMapper.convertValue(response, List.class),
            "source", deviceServiceUrl + "/api/v1/devices"
        );
    }

    public Map<String, Object> createAutomation(Map<String, Object> arguments) {
        boolean dryRun = booleanArg(arguments, "dryRun", true);
        Map<String, Object> payload = Map.of(
            "name", stringArg(arguments, "name", "JARVIS suggested automation"),
            "description", "Created or proposed by JARVIS AI Gateway",
            "condition", stringArg(arguments, "condition", "{}"),
            "action", stringArg(arguments, "action", "{}"),
            "enabled", false,
            "priority", intArg(arguments, "priority", 100)
        );

        if (dryRun) {
            return Map.of(
                "mode", "dry-run",
                "created", false,
                "payload", payload,
                "message", "Automation payload validado; no se envio al Automation Service."
            );
        }

        JsonNode response;
        String uri = "/api/v1/automation-rules";
        try {
            response = webClientBuilder
                .baseUrl(automationServiceUrl)
                .build()
                .post()
                .uri(uri)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block(Duration.ofMillis(timeoutMs));
        } catch (Exception ex) {
            throw backendUnavailable(automationServiceUrl, uri, ex);
        }

        return Map.of(
            "mode", "real",
            "created", true,
            "automation", objectMapper.convertValue(response, Map.class),
            "source", automationServiceUrl + "/api/v1/automation-rules"
        );
    }

    public Map<String, Object> postEvent(Map<String, Object> event) {
        JsonNode response;
        String uri = "/api/v1/events";
        try {
            response = webClientBuilder
                .baseUrl(eventServiceUrl)
                .build()
                .post()
                .uri(uri)
                .bodyValue(event)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block(Duration.ofMillis(timeoutMs));
        } catch (Exception ex) {
            throw backendUnavailable(eventServiceUrl, uri, ex);
        }

        return Map.of(
            "mode", "real",
            "created", true,
            "response", objectMapper.convertValue(response, Map.class),
            "source", eventServiceUrl + "/api/v1/events"
        );
    }

    private Map<String, Object> health(String baseUrl, String path) {
        try {
            JsonNode response = get(baseUrl, path);
            String status = response.path("status").asText("UP");
            return Map.of("status", status, "mode", "real", "url", baseUrl + path);
        } catch (Exception ex) {
            return Map.of("status", "DOWN", "mode", "failed", "url", baseUrl + path, "error", ex.getMessage());
        }
    }

    private JsonNode get(String baseUrl, String uri) {
        try {
            return webClientBuilder
                .baseUrl(baseUrl)
                .build()
                .get()
                .uri(uri)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block(Duration.ofMillis(timeoutMs));
        } catch (Exception ex) {
            throw backendUnavailable(baseUrl, uri, ex);
        }
    }

    private RuntimeException backendUnavailable(String baseUrl, String uri, Exception ex) {
        return new IllegalStateException(friendlyBackendError(baseUrl, uri, ex), ex);
    }

    private String friendlyBackendError(String baseUrl, String uri, Exception ex) {
        String service = serviceName(baseUrl);
        String technical = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
        String target = baseUrl + uri;

        if (technical.contains("Timeout on blocking read")) {
            return "%s no respondio en %d ms. Objetivo: %s. Si necesitas eventos reales, levanta mysql y %s; si solo estas probando IA/ESP32, el gateway puede seguir en modo degradado."
                .formatted(service, timeoutMs, target, service);
        }

        if (technical.contains("Failed to resolve")) {
            return "%s no se puede resolver por DNS desde ai-gateway. Objetivo: %s. Normalmente pasa cuando ai-gateway esta levantado sin el resto del compose."
                .formatted(service, target);
        }

        if (technical.contains("Connection refused")) {
            return "%s rechazo la conexion. Objetivo: %s. Verifica que el contenedor este arriba, saludable y exponiendo su puerto."
                .formatted(service, target);
        }

        return "%s no disponible. Objetivo: %s. Detalle: %s".formatted(service, target, technical);
    }

    private String serviceName(String baseUrl) {
        if (baseUrl == null) {
            return "backend service";
        }
        if (baseUrl.contains("event-service") || baseUrl.contains(":8082")) {
            return "event-service";
        }
        if (baseUrl.contains("device-service") || baseUrl.contains(":8081")) {
            return "device-service";
        }
        if (baseUrl.contains("automation-service") || baseUrl.contains(":8083")) {
            return "automation-service";
        }
        if (baseUrl.contains("ai-service") || baseUrl.contains(":8085")) {
            return "ai-service";
        }
        return "backend service";
    }

    private List<Map<String, Object>> toEventList(JsonNode page) {
        JsonNode content = page.has("content") ? page.get("content") : page;
        if (content == null || !content.isArray()) {
            return List.of();
        }
        return objectMapper.convertValue(content, List.class);
    }

    private Object extractPayloadValue(Object payload, String field) {
        if (payload == null || field == null) {
            return "";
        }
        try {
            JsonNode payloadNode = payload instanceof String text
                ? objectMapper.readTree(text)
                : objectMapper.valueToTree(payload);
            JsonNode value = payloadNode.get(field);
            if (value == null || value.isNull()) {
                return "";
            }
            if (value.isNumber()) {
                return value.numberValue();
            }
            if (value.isBoolean()) {
                return value.booleanValue();
            }
            return value.asText();
        } catch (Exception ex) {
            log.warn("Could not parse payload field {} from {}", field, payload);
            return "";
        }
    }

    private String stringArg(Map<String, Object> args, String key, String fallback) {
        Object value = args == null ? null : args.get(key);
        return value == null || String.valueOf(value).isBlank() ? fallback : String.valueOf(value);
    }

    private int intArg(Map<String, Object> args, String key, int fallback) {
        Object value = args == null ? null : args.get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return value == null ? fallback : Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private boolean booleanArg(Map<String, Object> args, String key, boolean fallback) {
        Object value = args == null ? null : args.get(key);
        return value == null ? fallback : Boolean.parseBoolean(String.valueOf(value));
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
