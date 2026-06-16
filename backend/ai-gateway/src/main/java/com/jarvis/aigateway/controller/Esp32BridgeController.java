package com.jarvis.aigateway.controller;

import com.jarvis.aigateway.bridge.Esp32BridgeService;
import com.jarvis.aigateway.bridge.Esp32EventRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/bridge/esp32")
@RequiredArgsConstructor
public class Esp32BridgeController {
    private final Esp32BridgeService esp32BridgeService;

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        return ResponseEntity.ok(esp32BridgeService.status());
    }

    @PostMapping("/heartbeat")
    public ResponseEntity<Map<String, Object>> heartbeat(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @RequestHeader(value = "X-Device-Id", required = false) String deviceId,
        @RequestHeader(value = "X-Device-Key", required = false) String deviceKey,
        @Valid @RequestBody Esp32EventRequest payload
    ) {
        return authenticated(
            deviceId,
            payload.deviceId(),
            authorization,
            deviceKey,
            () -> esp32BridgeService.heartbeat(payload.asMap())
        );
    }

    @PostMapping("/events")
    public ResponseEntity<Map<String, Object>> event(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @RequestHeader(value = "X-Device-Id", required = false) String deviceId,
        @RequestHeader(value = "X-Device-Key", required = false) String deviceKey,
        @Valid @RequestBody Esp32EventRequest payload
    ) {
        return authenticated(
            deviceId,
            payload.deviceId(),
            authorization,
            deviceKey,
            () -> esp32BridgeService.event(payload.asMap())
        );
    }

    @PostMapping("/message")
    public ResponseEntity<Map<String, Object>> message(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @RequestHeader(value = "X-Device-Id", required = false) String deviceId,
        @RequestHeader(value = "X-Device-Key", required = false) String deviceKey,
        @RequestBody Map<String, Object> payload
    ) {
        return authenticated(deviceId, deviceId, authorization, deviceKey, () -> esp32BridgeService.message(payload));
    }

    @PostMapping(value = "/audio", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, Object>> audio(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @RequestHeader(value = "X-Device-Id", required = false) String deviceId,
        @RequestHeader(value = "X-Device-Key", required = false) String deviceKey,
        @RequestParam("audio") MultipartFile audio,
        @RequestParam(value = "schemaVersion", defaultValue = "1.0") String schemaVersion,
        @RequestParam(value = "firmwareVersion", defaultValue = "0.3.0") String firmwareVersion,
        @RequestParam(value = "eventType", defaultValue = "user.audio") String eventType,
        @RequestParam(value = "contentFormat", defaultValue = "wav") String contentFormat
    ) {
        return authenticated(deviceId, deviceId, authorization, deviceKey, () ->
            esp32BridgeService.audio(audio, schemaVersion, firmwareVersion, eventType, contentFormat)
        );
    }

    @PostMapping("/simulate")
    public ResponseEntity<Map<String, Object>> simulate(@RequestBody Map<String, Object> payload) {
        return ResponseEntity.ok(esp32BridgeService.simulate(payload));
    }

    private ResponseEntity<Map<String, Object>> authenticated(
        String headerDeviceId,
        String payloadDeviceId,
        String authorization,
        String deviceKey,
        BridgeAction action
    ) {
        try {
            esp32BridgeService.validate(headerDeviceId, authorization, deviceKey);
            if (payloadDeviceId == null || !payloadDeviceId.equals(headerDeviceId)) {
                throw new SecurityException("Payload deviceId does not match authenticated device");
            }
            return ResponseEntity.ok(action.execute());
        } catch (SecurityException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "accepted", false,
                "mode", "auth_failed",
                "error", ex.getMessage()
            ));
        }
    }

    private interface BridgeAction {
        Map<String, Object> execute();
    }
}
