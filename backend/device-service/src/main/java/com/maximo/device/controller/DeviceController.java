package com.maximo.device.controller;

import com.maximo.device.dto.DeviceDTO;
import com.maximo.device.entity.Device;
import com.maximo.device.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller: DeviceController
 * 
 * Endpoints:
 * - POST /api/v1/devices - Registrar dispositivo
 * - GET /api/v1/devices - Listar dispositivos
 * - GET /api/v1/devices/{deviceId} - Obtener dispositivo
 * - PUT /api/v1/devices/{deviceId} - Actualizar dispositivo
 * - DELETE /api/v1/devices/{deviceId} - Eliminar dispositivo
 * - PATCH /api/v1/devices/{deviceId}/status - Cambiar status
 * - GET /api/v1/devices/{deviceId}/health - Health check
 * - POST /api/v1/devices/{deviceId}/heartbeat - Registrar actividad
 */
@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Devices", description = "Device management")
public class DeviceController {

    private final DeviceService deviceService;

    /**
     * POST /api/v1/devices
     * Registrar nuevo dispositivo
     */
    @PostMapping
    @Operation(summary = "Register device", description = "Register a new IoT device")
    public ResponseEntity<DeviceDTO> registerDevice(
        @RequestBody DeviceDTO deviceDTO
    ) {
        log.info("POST /api/v1/devices - Registering device: {}", deviceDTO.getDeviceId());

        // TODO: Obtener userId desde autenticación
        Long userId = 1L; // Hardcoded en MVP

        Device registeredDevice = deviceService.registerDevice(deviceDTO, userId);
        DeviceDTO responseDTO = DeviceDTO.fromEntity(registeredDevice);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(responseDTO);
    }

    /**
     * GET /api/v1/devices
     * Listar todos los dispositivos del usuario
     */
    @GetMapping
    @Operation(summary = "List devices", description = "Get all devices for current user")
    public ResponseEntity<List<DeviceDTO>> listDevices() {
        log.debug("GET /api/v1/devices");

        // TODO: Obtener userId desde autenticación
        Long userId = 1L;

        List<Device> devices = deviceService.getUserDevices(userId);
        List<DeviceDTO> response = devices.stream()
            .map(DeviceDTO::fromEntity)
            .toList();

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/devices/{deviceId}
     * Obtener dispositivo específico
     */
    @GetMapping("/{deviceId}")
    @Operation(summary = "Get device", description = "Get a specific device")
    public ResponseEntity<DeviceDTO> getDevice(
        @PathVariable String deviceId
    ) {
        log.debug("GET /api/v1/devices/{}", deviceId);

        // TODO: Obtener userId desde autenticación
        Long userId = 1L;

        Device device = deviceService.getDevice(deviceId, userId);
        return ResponseEntity.ok(DeviceDTO.fromEntity(device));
    }

    /**
     * PUT /api/v1/devices/{deviceId}
     * Actualizar dispositivo
     */
    @PutMapping("/{deviceId}")
    @Operation(summary = "Update device", description = "Update device information")
    public ResponseEntity<DeviceDTO> updateDevice(
        @PathVariable String deviceId,
        @RequestBody DeviceDTO deviceDTO
    ) {
        log.info("PUT /api/v1/devices/{} - Updating device", deviceId);

        // TODO: Obtener userId desde autenticación
        Long userId = 1L;

        Device updatedDevice = deviceService.updateDevice(deviceId, deviceDTO, userId);
        return ResponseEntity.ok(DeviceDTO.fromEntity(updatedDevice));
    }

    /**
     * DELETE /api/v1/devices/{deviceId}
     * Eliminar (soft delete) dispositivo
     */
    @DeleteMapping("/{deviceId}")
    @Operation(summary = "Delete device", description = "Delete a device (soft delete)")
    public ResponseEntity<Void> deleteDevice(
        @PathVariable String deviceId
    ) {
        log.info("DELETE /api/v1/devices/{}", deviceId);

        // TODO: Obtener userId desde autenticación
        Long userId = 1L;

        deviceService.deleteDevice(deviceId, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH /api/v1/devices/{deviceId}/status
     * Cambiar status del dispositivo
     */
    @PatchMapping("/{deviceId}/status")
    @Operation(summary = "Update device status", description = "Change device status (ACTIVE, INACTIVE, ERROR, MAINTENANCE)")
    public ResponseEntity<DeviceDTO> updateStatus(
        @PathVariable String deviceId,
        @RequestParam String status
    ) {
        log.info("PATCH /api/v1/devices/{}/status - Setting status: {}", deviceId, status);

        // TODO: Obtener userId desde autenticación
        Long userId = 1L;

        Device updatedDevice = deviceService.updateDeviceStatus(deviceId, status, userId);
        return ResponseEntity.ok(DeviceDTO.fromEntity(updatedDevice));
    }

    /**
     * GET /api/v1/devices/{deviceId}/health
     * Obtener health status del dispositivo
     */
    @GetMapping("/{deviceId}/health")
    @Operation(summary = "Get device health", description = "Get health status of a device")
    public ResponseEntity<DeviceService.HealthStatus> getHealth(
        @PathVariable String deviceId
    ) {
        log.debug("GET /api/v1/devices/{}/health", deviceId);

        // TODO: Obtener userId desde autenticación
        Long userId = 1L;

        DeviceService.HealthStatus health = deviceService.getHealthStatus(deviceId, userId);
        return ResponseEntity.ok(health);
    }

    /**
     * POST /api/v1/devices/{deviceId}/heartbeat
     * Registrar heartbeat del dispositivo
     * 
     * Este endpoint es llamado por dispositivos para indicar que están vivos
     */
    @PostMapping("/{deviceId}/heartbeat")
    @Operation(summary = "Record heartbeat", description = "Device sends heartbeat to indicate it's alive")
    public ResponseEntity<Void> recordHeartbeat(
        @PathVariable String deviceId
    ) {
        log.debug("POST /api/v1/devices/{}/heartbeat", deviceId);

        deviceService.recordHeartbeat(deviceId);
        return ResponseEntity.ok().build();
    }

    /**
     * POST /api/v1/devices/{deviceId}/activity
     * Registrar actividad (evento recibido)
     */
    @PostMapping("/{deviceId}/activity")
    @Operation(summary = "Record activity", description = "Record device activity (event received)")
    public ResponseEntity<Void> recordActivity(
        @PathVariable String deviceId
    ) {
        log.debug("POST /api/v1/devices/{}/activity", deviceId);

        deviceService.recordActivity(deviceId);
        return ResponseEntity.ok().build();
    }
}
