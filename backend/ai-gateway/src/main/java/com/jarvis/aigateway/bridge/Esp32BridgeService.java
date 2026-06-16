package com.jarvis.aigateway.bridge;

import com.jarvis.aigateway.dto.AiChatRequest;
import com.jarvis.aigateway.dto.AiChatResponse;
import com.jarvis.aigateway.security.DeviceApiKeyValidator;
import com.jarvis.aigateway.service.AiOrchestratorService;
import com.jarvis.aigateway.service.BackendHttpClient;
import com.jarvis.aigateway.stt.SpeechToTextRequest;
import com.jarvis.aigateway.stt.SpeechToTextResult;
import com.jarvis.aigateway.stt.SpeechToTextService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
public class Esp32BridgeService {
    private final DeviceApiKeyValidator apiKeyValidator;
    private final BackendHttpClient backendHttpClient;
    private final AiOrchestratorService aiOrchestratorService;
    private final SpeechToTextService speechToTextService;
    private final AtomicReference<Esp32DeviceState> state = new AtomicReference<>();
    private final AtomicReference<Instant> lastAudioAt = new AtomicReference<>();

    @Value("${jarvis.devices.esp32.stale-after-ms:90000}")
    private long staleAfterMs;

    @Value("${jarvis.devices.esp32.audio.max-bytes:262144}")
    private long maxAudioBytes;

    @Value("${jarvis.devices.esp32.audio.min-interval-ms:3000}")
    private long minAudioIntervalMs;

    public Map<String, Object> status() {
        Esp32DeviceState current = state.get();
        long heartbeatAgeMs = heartbeatAgeMs(current);
        long lastSeenAgeMs = current == null ? -1 : ageMs(current.lastSeen());
        boolean simulated = current != null
            && ("simulated".equalsIgnoreCase(current.status()) || "simulated".equalsIgnoreCase(current.mode()));
        boolean connected = current != null
            && ((heartbeatAgeMs >= 0 && heartbeatAgeMs <= staleAfterMs)
                || (lastSeenAgeMs >= 0 && lastSeenAgeMs <= staleAfterMs))
            && !simulated;
        String reportedStatus = current == null ? "waiting" : simulated ? "simulated" : connected ? "online" : "stale";

        return Map.of(
            "bridge", "esp32-http-local",
            "deviceId", apiKeyValidator.expectedDeviceId(),
            "apiKeyConfigured", apiKeyValidator.configured(),
            "connected", connected,
            "status", reportedStatus,
            "heartbeatAgeMs", heartbeatAgeMs,
            "lastSeenAgeMs", lastSeenAgeMs,
            "staleAfterMs", staleAfterMs,
            "state", current == null ? Map.of(
                "status", "waiting",
                "message", "No ESP32 heartbeat received yet"
            ) : current,
            "contract", Map.of(
                "schemaVersion", "1.0",
                "transport", "http",
                "safeMode", true
            )
        );
    }

    public Map<String, Object> heartbeat(Map<String, Object> payload) {
        String eventId = string(payload, "eventId", "");
        String deviceId = string(payload, "deviceId", apiKeyValidator.expectedDeviceId());
        Esp32DeviceState previous = existing();
        Map<String, Object> body = map(payload.get("payload"));
        Map<String, Object> metadata = map(payload.get("metadata"));
        Esp32DeviceState next = Esp32DeviceState.builder()
            .deviceId(deviceId)
            .firmwareVersion(string(payload, "firmwareVersion", "unknown"))
            .schemaVersion(string(payload, "schemaVersion", "1.0"))
            .status("online")
            .transport("http")
            .lastSeen(Instant.now())
            .lastHeartbeat(Instant.now())
            .lastEventAt(previous == null ? null : previous.lastEventAt())
            .lastEventType(previous == null ? "" : previous.lastEventType())
            .lastMessage(previous == null ? "" : previous.lastMessage())
            .lastTranscript(previous == null ? "" : previous.lastTranscript())
            .lastAiResponse(previous == null ? "" : previous.lastAiResponse())
            .lastError("")
            .mode("real-bridge")
            .traceId(previous == null ? "" : previous.traceId())
            .sttProvider(previous == null ? "" : previous.sttProvider())
            .rssi(number(body.get("rssi"), previous == null ? null : previous.rssi()))
            .freeHeap(number(body.get("freeHeap"), previous == null ? null : previous.freeHeap()))
            .audioCapable(bool(metadata.get("audioCapable"), previous == null ? null : previous.audioCapable()))
            .lastAudioSummary(previous == null ? Map.of() : previous.lastAudioSummary())
            .metadata(metadata)
            .build();
        state.set(next);
        return Map.of(
            "accepted", true,
            "eventId", eventId,
            "receivedAt", Instant.now().toString(),
            "mode", "real-bridge",
            "state", next
        );
    }

    public Map<String, Object> event(Map<String, Object> event) {
        String eventId = string(event, "eventId", "");
        String deviceId = string(event, "deviceId", apiKeyValidator.expectedDeviceId());
        String eventType = string(event, "eventType", "unknown");
        Esp32DeviceState previous = existing();
        Map<String, Object> body = map(event.get("payload"));
        Map<String, Object> metadata = map(event.get("metadata"));
        state.set(Esp32DeviceState.builder()
            .deviceId(deviceId)
            .firmwareVersion(string(event, "firmwareVersion", previous == null ? "unknown" : previous.firmwareVersion()))
            .schemaVersion(string(event, "schemaVersion", "1.0"))
            .status("online")
            .transport("http")
            .lastSeen(Instant.now())
            .lastHeartbeat(previous == null ? null : previous.lastHeartbeat())
            .lastEventAt(Instant.now())
            .lastEventType(eventType)
            .lastMessage(previous == null ? "" : previous.lastMessage())
            .lastTranscript(previous == null ? "" : previous.lastTranscript())
            .lastAiResponse(previous == null ? "" : previous.lastAiResponse())
            .lastError("")
            .mode("real-bridge")
            .traceId(previous == null ? "" : previous.traceId())
            .sttProvider(previous == null ? "" : previous.sttProvider())
            .rssi(number(metadata.get("signalStrength"), previous == null ? null : previous.rssi()))
            .freeHeap(number(body.get("freeHeap"), previous == null ? null : previous.freeHeap()))
            .audioCapable(bool(metadata.get("audioCapable"), previous == null ? null : previous.audioCapable()))
            .lastAudioSummary(previous == null ? Map.of() : previous.lastAudioSummary())
            .metadata(metadata)
            .build());

        try {
            Map<String, Object> backendResult = backendHttpClient.postEvent(event);
            return Map.of(
                "accepted", true,
                "eventId", eventId,
                "receivedAt", Instant.now().toString(),
                "mode", "real-backend",
                "eventType", eventType,
                "backend", backendResult
            );
        } catch (Exception ex) {
            return Map.of(
                "accepted", false,
                "mode", "bridge-only",
                "eventType", eventType,
                "error", ex.getMessage(),
                "message", "ESP32 event was received by AI Gateway, but Event Service is unavailable"
            );
        }
    }

    public Map<String, Object> message(Map<String, Object> payload) {
        String deviceId = string(payload, "deviceId", apiKeyValidator.expectedDeviceId());
        String eventType = string(payload, "eventType", "user.message");
        String message = extractMessage(payload);
        Esp32DeviceState previous = existing();
        Map<String, Object> body = map(payload.get("payload"));
        Map<String, Object> metadata = map(payload.get("metadata"));
        boolean audioSummary = "user.audio_summary".equalsIgnoreCase(eventType);
        Map<String, Object> lastAudioSummary = audioSummary ? body : previous == null ? Map.of() : previous.lastAudioSummary();
        Esp32DeviceState next = Esp32DeviceState.builder()
            .deviceId(deviceId)
            .firmwareVersion(string(payload, "firmwareVersion", previous == null ? "unknown" : previous.firmwareVersion()))
            .schemaVersion(string(payload, "schemaVersion", "1.0"))
            .status("online")
            .transport("http")
            .lastSeen(Instant.now())
            .lastHeartbeat(previous == null ? null : previous.lastHeartbeat())
            .lastEventAt(Instant.now())
            .lastEventType(eventType)
            .lastMessage(message)
            .lastTranscript(previous == null ? "" : previous.lastTranscript())
            .lastAiResponse(previous == null ? "" : previous.lastAiResponse())
            .lastError("")
            .mode("ai-gateway")
            .traceId(previous == null ? "" : previous.traceId())
            .sttProvider(previous == null ? "" : previous.sttProvider())
            .rssi(number(metadata.get("signalStrength"), previous == null ? null : previous.rssi()))
            .freeHeap(number(body.get("freeHeap"), previous == null ? null : previous.freeHeap()))
            .audioCapable(bool(metadata.get("input"), previous == null ? null : previous.audioCapable()))
            .lastAudioSummary(lastAudioSummary)
            .metadata(metadata)
            .build();
        state.set(next);

        AiChatResponse response;
        try {
            response = aiOrchestratorService.process(AiChatRequest.builder()
                .message(message)
                .sessionId("esp32_" + deviceId)
                .userId(1L)
                .role("OPERATOR")
                .inputType(audioSummary ? "esp32-audio-summary" : "esp32-http")
                .metadata(Map.of("source", "esp32", "deviceId", deviceId, "eventType", eventType))
                .build());
        } catch (Exception ex) {
            state.set(copy(next)
                .lastSeen(Instant.now())
                .lastError(safeError(ex))
                .mode("ai-error")
                .build());
            return Map.of(
                "accepted", false,
                "mode", "ai-error",
                "deviceId", deviceId,
                "eventType", eventType,
                "error", safeError(ex),
                "message", "ESP32 message was received, but JARVIS could not complete the AI response"
            );
        }

        state.set(Esp32DeviceState.builder()
            .deviceId(next.deviceId())
            .firmwareVersion(next.firmwareVersion())
            .schemaVersion(next.schemaVersion())
            .status(next.status())
            .transport(next.transport())
            .lastSeen(Instant.now())
            .lastHeartbeat(next.lastHeartbeat())
            .lastEventAt(next.lastEventAt())
            .lastEventType(next.lastEventType())
            .lastMessage(next.lastMessage())
            .lastTranscript(next.lastTranscript())
            .lastAiResponse(response.getResponse())
            .lastError("")
            .mode("ai-gateway")
            .traceId(next.traceId())
            .sttProvider(next.sttProvider())
            .rssi(next.rssi())
            .freeHeap(next.freeHeap())
            .audioCapable(next.audioCapable())
            .lastAudioSummary(next.lastAudioSummary())
            .metadata(next.metadata())
            .build());

        return Map.of(
            "accepted", true,
            "mode", "ai-gateway",
            "deviceId", deviceId,
            "eventType", eventType,
            "provider", response.getProvider() == null ? "unknown" : response.getProvider(),
            "response", response.getResponse(),
            "actionsTaken", response.getActionsTaken()
        );
    }

    public Map<String, Object> audio(
        MultipartFile audio,
        String schemaVersion,
        String firmwareVersion,
        String eventType,
        String contentFormat
    ) {
        String traceId = UUID.randomUUID().toString();
        if (audio == null || audio.isEmpty()) {
            return audioError(traceId, "empty_audio", "Audio file is required");
        }
        if (audio.getSize() > maxAudioBytes) {
            return audioError(traceId, "audio_too_large", "Audio exceeds max bytes: " + maxAudioBytes);
        }
        if (rateLimited()) {
            return audioError(traceId, "rate_limited", "Audio requests are too frequent for this device");
        }
        if (!"1.0".equals(schemaVersion)) {
            return audioError(traceId, "invalid_schema", "Unsupported schemaVersion: " + schemaVersion);
        }

        byte[] bytes;
        try {
            bytes = audio.getBytes();
        } catch (IOException ex) {
            return audioError(traceId, "audio_read_failed", "Could not read uploaded audio");
        }

        String deviceId = apiKeyValidator.expectedDeviceId();
        Esp32DeviceState previous = existing();
        state.set(Esp32DeviceState.builder()
            .deviceId(deviceId)
            .firmwareVersion(blank(firmwareVersion, previous == null ? "unknown" : previous.firmwareVersion()))
            .schemaVersion(schemaVersion)
            .status("online")
            .transport("http")
            .lastSeen(Instant.now())
            .lastHeartbeat(previous == null ? null : previous.lastHeartbeat())
            .lastEventAt(Instant.now())
            .lastEventType(blank(eventType, "user.audio"))
            .lastMessage("Audio upload received")
            .lastTranscript(previous == null ? "" : previous.lastTranscript())
            .lastAiResponse(previous == null ? "" : previous.lastAiResponse())
            .lastError("")
            .mode("stt-processing")
            .traceId(traceId)
            .sttProvider("")
            .rssi(previous == null ? null : previous.rssi())
            .freeHeap(previous == null ? null : previous.freeHeap())
            .audioCapable(true)
            .lastAudioSummary(Map.of(
                "bytes", bytes.length,
                "filename", safeFilename(audio.getOriginalFilename()),
                "contentType", blank(audio.getContentType(), "application/octet-stream"),
                "contentFormat", blank(contentFormat, "wav")
            ))
            .metadata(Map.of("source", "esp32", "transport", "http", "input", "i2s-audio"))
            .build());

        SpeechToTextResult stt = speechToTextService.transcribe(SpeechToTextRequest.builder()
            .traceId(traceId)
            .deviceId(deviceId)
            .filename(safeFilename(audio.getOriginalFilename()))
            .contentType(blank(audio.getContentType(), "audio/wav"))
            .audioBytes(bytes)
            .build());

        if (stt.transcript() == null || stt.transcript().isBlank()) {
            state.set(copy(existing())
                .lastSeen(Instant.now())
                .lastError(stt.error() == null ? "STT failed" : stt.error())
                .mode("stt-error")
                .sttProvider(stt.provider())
                .build());
            Map<String, Object> failed = new LinkedHashMap<>();
            failed.put("accepted", false);
            failed.put("deviceId", deviceId);
            failed.put("traceId", traceId);
            failed.put("transcript", "");
            failed.put("response", "");
            failed.put("provider", "none");
            failed.put("sttProvider", stt.provider());
            failed.put("attemptedProviders", List.of());
            failed.put("sttAttemptedProviders", stt.attemptedProviders());
            failed.put("actionsTaken", List.of());
            failed.put("error", stt.error() == null ? "STT failed" : stt.error());
            return failed;
        }

        AiChatResponse ai = aiOrchestratorService.process(AiChatRequest.builder()
            .message("Transcripcion de audio desde ESP32: " + stt.transcript() + ". Responde breve para pantalla OLED.")
            .sessionId("esp32_audio_" + deviceId)
            .userId(1L)
            .role("OPERATOR")
            .inputType("esp32-audio")
            .metadata(Map.of("source", "esp32", "deviceId", deviceId, "traceId", traceId, "sttProvider", stt.provider()))
            .build());

        state.set(copy(existing())
            .lastSeen(Instant.now())
            .lastTranscript(stt.transcript())
            .lastAiResponse(ai.getResponse())
            .lastError("")
            .mode("ai-gateway")
            .sttProvider(stt.provider())
            .build());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("accepted", true);
        result.put("deviceId", deviceId);
        result.put("traceId", traceId);
        result.put("transcript", stt.transcript());
        result.put("response", ai.getResponse());
        result.put("provider", ai.getProvider() == null ? "unknown" : ai.getProvider());
        result.put("model", ai.getModel() == null ? "unknown" : ai.getModel());
        result.put("sttProvider", stt.provider());
        result.put("sttMock", stt.mock());
        result.put("attemptedProviders", ai.getAttemptedProviders() == null ? List.of() : ai.getAttemptedProviders());
        result.put("sttAttemptedProviders", stt.attemptedProviders());
        result.put("actionsTaken", ai.getActionsTaken() == null ? List.of() : ai.getActionsTaken());
        result.put("error", "");
        return result;
    }

    public Map<String, Object> simulate(Map<String, Object> payload) {
        String deviceId = string(payload, "deviceId", apiKeyValidator.expectedDeviceId());
        String eventType = string(payload, "eventType", "simulated.heartbeat");
        Esp32DeviceState next = Esp32DeviceState.builder()
            .deviceId(deviceId)
            .firmwareVersion(string(payload, "firmwareVersion", "simulated"))
            .schemaVersion(string(payload, "schemaVersion", "1.0"))
            .status("simulated")
            .transport("http")
            .lastSeen(Instant.now())
            .lastHeartbeat(Instant.now())
            .lastEventAt(Instant.now())
            .lastEventType(eventType)
            .lastMessage(string(payload, "message", "Simulated ESP32 event"))
            .lastTranscript("")
            .lastAiResponse("")
            .lastError("")
            .mode("simulated")
            .traceId("")
            .sttProvider("")
            .rssi(number(payload.get("rssi"), -55))
            .freeHeap(number(payload.get("freeHeap"), 220000))
            .audioCapable(bool(payload.get("audioCapable"), true))
            .lastAudioSummary(Map.of())
            .metadata(Map.of("source", "jarvis-web", "simulated", true))
            .build();
        state.set(next);
        return Map.of("accepted", true, "mode", "simulated", "state", next);
    }

    public void validate(String deviceId, String authorization, String deviceKey) {
        apiKeyValidator.validate(deviceId, authorization, deviceKey);
    }

    private Esp32DeviceState existing() {
        return state.get();
    }

    private long heartbeatAgeMs(Esp32DeviceState current) {
        if (current == null || current.lastHeartbeat() == null) {
            return -1;
        }
        return ageMs(current.lastHeartbeat());
    }

    private long ageMs(Instant instant) {
        if (instant == null) {
            return -1;
        }
        return Duration.between(instant, Instant.now()).toMillis();
    }

    private String extractMessage(Map<String, Object> payload) {
        Object nested = payload.get("payload");
        if (nested instanceof Map<?, ?> nestedMap) {
            Object message = nestedMap.get("message");
            if (message != null && !String.valueOf(message).isBlank()) {
                return String.valueOf(message);
            }
        }
        return string(payload, "message", "Hola JARVIS");
    }

    private Esp32DeviceState.Esp32DeviceStateBuilder copy(Esp32DeviceState current) {
        return Esp32DeviceState.builder()
            .deviceId(current.deviceId())
            .firmwareVersion(current.firmwareVersion())
            .schemaVersion(current.schemaVersion())
            .status(current.status())
            .transport(current.transport())
            .lastSeen(current.lastSeen())
            .lastHeartbeat(current.lastHeartbeat())
            .lastEventAt(current.lastEventAt())
            .lastEventType(current.lastEventType())
            .lastMessage(current.lastMessage())
            .lastTranscript(current.lastTranscript())
            .lastAiResponse(current.lastAiResponse())
            .lastError(current.lastError())
            .mode(current.mode())
            .traceId(current.traceId())
            .sttProvider(current.sttProvider())
            .rssi(current.rssi())
            .freeHeap(current.freeHeap())
            .audioCapable(current.audioCapable())
            .lastAudioSummary(current.lastAudioSummary())
            .metadata(current.metadata());
    }

    private String safeError(Exception ex) {
        String message = ex.getMessage();
        if (message == null || message.isBlank()) {
            return ex.getClass().getSimpleName();
        }
        return message.length() > 240 ? message.substring(0, 240) : message;
    }

    private Integer number(Object value, Integer fallback) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value != null) {
            try {
                return Integer.parseInt(String.valueOf(value));
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    private Boolean bool(Object value, Boolean fallback) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        if (value instanceof String text) {
            if ("microphone".equalsIgnoreCase(text) || "audio".equalsIgnoreCase(text)) {
                return true;
            }
            if ("true".equalsIgnoreCase(text) || "false".equalsIgnoreCase(text)) {
                return Boolean.parseBoolean(text);
            }
        }
        return fallback;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> map(Object value) {
        if (value instanceof Map<?, ?> map) {
            return new LinkedHashMap<>((Map<String, Object>) map);
        }
        return Map.of();
    }

    private String string(Map<String, Object> payload, String key, String fallback) {
        Object value = payload == null ? null : payload.get(key);
        return value == null || String.valueOf(value).isBlank() ? fallback : String.valueOf(value);
    }

    private boolean rateLimited() {
        Instant now = Instant.now();
        Instant previous = lastAudioAt.get();
        if (previous != null && Duration.between(previous, now).toMillis() < minAudioIntervalMs) {
            return true;
        }
        lastAudioAt.set(now);
        return false;
    }

    private Map<String, Object> audioError(String traceId, String code, String message) {
        return Map.of(
            "accepted", false,
            "deviceId", apiKeyValidator.expectedDeviceId(),
            "traceId", traceId,
            "transcript", "",
            "response", "",
            "provider", "none",
            "sttProvider", "none",
            "attemptedProviders", List.of(),
            "actionsTaken", List.of(),
            "error", code + ": " + message
        );
    }

    private String safeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            return "esp32-audio.wav";
        }
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private String blank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
