package com.maximo.device.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.maximo.device.entity.Device;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

/**
 * DTO: DeviceDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceDTO {

    @JsonProperty("deviceId")
    private String deviceId;

    @JsonProperty("name")
    private String name;

    @JsonProperty("deviceType")
    private String deviceType;

    @JsonProperty("location")
    private String location;

    @JsonProperty("status")
    private String status;

    @JsonProperty("firmwareVersion")
    private String firmwareVersion;

    @JsonProperty("metadata")
    private String metadata;

    @JsonProperty("lastSeen")
    private Instant lastSeen;

    @JsonProperty("lastHeartbeat")
    private Instant lastHeartbeat;

    @JsonProperty("isOnline")
    private Boolean isOnline;

    @JsonProperty("createdAt")
    private Instant createdAt;

    @JsonProperty("updatedAt")
    private Instant updatedAt;

    /**
     * Convertir Entity a DTO
     */
    public static DeviceDTO fromEntity(Device entity) {
        return DeviceDTO.builder()
            .deviceId(entity.getDeviceId())
            .name(entity.getName())
            .deviceType(entity.getDeviceType())
            .location(entity.getLocation())
            .status(entity.getStatus().toString())
            .firmwareVersion(entity.getFirmwareVersion())
            .metadata(entity.getMetadata())
            .lastSeen(entity.getLastSeen())
            .lastHeartbeat(entity.getLastHeartbeat())
            .isOnline(entity.isOnline())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();
    }
}
