package com.maximo.device.repository;

import com.maximo.device.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository: DeviceRepository
 */
@Repository
public interface DeviceRepository extends JpaRepository<Device, String> {

    /**
     * Obtener dispositivos de un usuario
     */
    List<Device> findByUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(Long userId);

    /**
     * Obtener dispositivos activos de un usuario
     */
    @Query("SELECT d FROM Device d WHERE d.userId = :userId AND d.status = 'ACTIVE' AND d.deletedAt IS NULL")
    List<Device> findActiveDevicesByUserId(@Param("userId") Long userId);

    /**
     * Obtener dispositivo por ID y usuario (seguridad)
     */
    @Query("SELECT d FROM Device d WHERE d.deviceId = :deviceId AND d.userId = :userId")
    Optional<Device> findByDeviceIdAndUserId(
        @Param("deviceId") String deviceId,
        @Param("userId") Long userId
    );

    /**
     * Contar dispositivos de un usuario
     */
    long countByUserIdAndDeletedAtIsNull(Long userId);

    /**
     * Obtener dispositivos por tipo
     */
    List<Device> findByUserIdAndDeviceTypeAndDeletedAtIsNull(Long userId, String deviceType);

    /**
     * Obtener dispositivos offline (heartbeat no actualizado)
     */
    @Query(value = "SELECT * FROM devices WHERE lastHeartbeat IS NULL OR lastHeartbeat < DATE_SUB(NOW(), INTERVAL 5 MINUTE) AND deletedAt IS NULL", 
           nativeQuery = true)
    List<Device> findOfflineDevices();
}
