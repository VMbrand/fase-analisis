package com.jarvis.aigateway.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DeviceApiKeyValidator {
    private final String expectedDeviceId;
    private final String expectedApiKey;
    private final boolean authRequired;

    public DeviceApiKeyValidator(
        @Value("${jarvis.devices.esp32.device-id:esp32_01}") String expectedDeviceId,
        @Value("${jarvis.devices.esp32.api-key:}") String expectedApiKey,
        @Value("${jarvis.devices.auth-required:true}") boolean authRequired
    ) {
        this.expectedDeviceId = expectedDeviceId;
        this.expectedApiKey = expectedApiKey;
        this.authRequired = authRequired;
    }

    public void validate(String deviceId, String authorizationHeader, String deviceKeyHeader) {
        if (!authRequired) {
            return;
        }
        if (expectedApiKey == null || expectedApiKey.isBlank()) {
            throw new SecurityException("ESP32 API key is not configured on the backend");
        }
        if (deviceId == null || !deviceId.equals(expectedDeviceId)) {
            throw new SecurityException("Unknown ESP32 device");
        }

        String presentedKey = extractKey(authorizationHeader, deviceKeyHeader);
        if (!constantTimeEquals(expectedApiKey, presentedKey)) {
            throw new SecurityException("Invalid ESP32 API key");
        }
    }

    public boolean configured() {
        return expectedApiKey != null && !expectedApiKey.isBlank();
    }

    public String expectedDeviceId() {
        return expectedDeviceId;
    }

    private String extractKey(String authorizationHeader, String deviceKeyHeader) {
        if (deviceKeyHeader != null && !deviceKeyHeader.isBlank()) {
            return deviceKeyHeader.trim();
        }
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            return "";
        }
        String prefix = "Bearer ";
        return authorizationHeader.startsWith(prefix)
            ? authorizationHeader.substring(prefix.length()).trim()
            : authorizationHeader.trim();
    }

    private boolean constantTimeEquals(String left, String right) {
        if (right == null) {
            right = "";
        }
        int result = left.length() ^ right.length();
        int max = Math.max(left.length(), right.length());
        for (int i = 0; i < max; i++) {
            char a = i < left.length() ? left.charAt(i) : 0;
            char b = i < right.length() ? right.charAt(i) : 0;
            result |= a ^ b;
        }
        return result == 0;
    }
}
