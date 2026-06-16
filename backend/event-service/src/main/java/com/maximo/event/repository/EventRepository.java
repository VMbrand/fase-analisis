package com.maximo.event.repository;

import com.maximo.shared.domain.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;

/**
 * Repository: EventRepository
 * CRUD para eventos + queries personalizadas
 */
@Repository
public interface EventRepository extends JpaRepository<Event, String> {

    /**
     * Obtener eventos por dispositivo con paginación
     */
    Page<Event> findByDeviceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
        String deviceId,
        Pageable pageable
    );

    /**
     * Obtener eventos por tipo en rango de fechas
     */
    Page<Event> findByEventTypeAndCreatedAtBetweenAndDeletedAtIsNullOrderByCreatedAtDesc(
        String eventType,
        Instant startTime,
        Instant endTime,
        Pageable pageable
    );

    /**
     * Obtener últimos eventos de un dispositivo
     */
    /**
     * Contar eventos por dispositivo en fecha
     */
    @Query("SELECT COUNT(e) FROM Event e WHERE e.deviceId = :deviceId " +
           "AND DATE(e.createdAt) = DATE(:date) AND e.deletedAt IS NULL")
    long countByDeviceIdAndDate(
        @Param("deviceId") String deviceId,
        @Param("date") Instant date
    );

    /**
     * Buscar eventos por rango de fecha y dispositivo
     */
    Page<Event> findByDeviceIdAndCreatedAtBetweenAndDeletedAtIsNullOrderByCreatedAtDesc(
        String deviceId,
        Instant startTime,
        Instant endTime,
        Pageable pageable
    );
}
