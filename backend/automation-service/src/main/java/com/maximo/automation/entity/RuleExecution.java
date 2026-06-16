package com.maximo.automation.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

/**
 * Entity: RuleExecution
 * Registra cada ejecución de una regla de automatización
 */
@Entity
@Table(name = "rule_executions", indexes = {
    @Index(name = "idx_ruleId", columnList = "ruleId"),
    @Index(name = "idx_eventId", columnList = "eventId"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_executedAt", columnList = "executedAt")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RuleExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long executionId;

    @Column(nullable = false)
    private Long ruleId;

    @Column(nullable = false, length = 50)
    private String eventId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExecutionStatus status;

    @Column(columnDefinition = "JSON")
    private String result;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @Column(nullable = false, updatable = false)
    private Instant executedAt;

    @PrePersist
    protected void onCreate() {
        executedAt = Instant.now();
    }

    public enum ExecutionStatus {
        SUCCESS,   // Regla evaluada y ejecutada con éxito
        FAILED,    // Error al ejecutar acción
        SKIPPED    // Condición no cumplida
    }
}
