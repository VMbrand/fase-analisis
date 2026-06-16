package com.maximo.automation.controller;

import com.maximo.automation.dto.AutomationRuleDTO;
import com.maximo.automation.entity.AutomationRule;
import com.maximo.automation.service.AutomationRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller: AutomationRuleController
 * 
 * Endpoints:
 * - POST /api/v1/automation-rules - Crear regla
 * - GET /api/v1/automation-rules - Listar reglas
 * - GET /api/v1/automation-rules/{ruleId} - Obtener regla
 * - PUT /api/v1/automation-rules/{ruleId} - Actualizar regla
 * - DELETE /api/v1/automation-rules/{ruleId} - Eliminar regla
 * - PATCH /api/v1/automation-rules/{ruleId}/toggle - Activar/desactivar
 */
@RestController
@RequestMapping("/api/v1/automation-rules")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Automation Rules", description = "Automation rule management")
public class AutomationRuleController {

    private final AutomationRuleService automationRuleService;

    /**
     * POST /api/v1/automation-rules
     * Crear nueva regla de automatización
     */
    @PostMapping
    @Operation(summary = "Create automation rule", description = "Create a new automation rule")
    public ResponseEntity<AutomationRuleDTO> createRule(
        @RequestBody AutomationRuleDTO ruleDTO
    ) {
        log.info("POST /api/v1/automation-rules - Creating rule: {}", ruleDTO.getName());

        AutomationRule createdRule = automationRuleService.createRule(ruleDTO);
        AutomationRuleDTO responseDTO = mapToDTO(createdRule);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(responseDTO);
    }

    /**
     * GET /api/v1/automation-rules
     * Listar todas las reglas del usuario
     */
    @GetMapping
    @Operation(summary = "List automation rules", description = "Get all automation rules for current user")
    public ResponseEntity<List<AutomationRuleDTO>> listRules() {
        log.debug("GET /api/v1/automation-rules");

        // TODO: Obtener userId desde autenticación
        Long userId = 1L; // Hardcoded en MVP

        List<AutomationRule> rules = automationRuleService.getRulesForUser(userId);
        List<AutomationRuleDTO> response = rules.stream()
            .map(this::mapToDTO)
            .toList();

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/automation-rules/{ruleId}
     * Obtener regla específica
     */
    @GetMapping("/{ruleId}")
    @Operation(summary = "Get automation rule", description = "Get a specific automation rule")
    public ResponseEntity<AutomationRuleDTO> getRule(
        @PathVariable Long ruleId
    ) {
        log.debug("GET /api/v1/automation-rules/{}", ruleId);

        AutomationRule rule = automationRuleService.getRule(ruleId);
        return ResponseEntity.ok(mapToDTO(rule));
    }

    /**
     * PUT /api/v1/automation-rules/{ruleId}
     * Actualizar regla
     */
    @PutMapping("/{ruleId}")
    @Operation(summary = "Update automation rule", description = "Update an automation rule")
    public ResponseEntity<AutomationRuleDTO> updateRule(
        @PathVariable Long ruleId,
        @RequestBody AutomationRuleDTO ruleDTO
    ) {
        log.info("PUT /api/v1/automation-rules/{} - Updating rule", ruleId);

        AutomationRule updatedRule = automationRuleService.updateRule(ruleId, ruleDTO);
        return ResponseEntity.ok(mapToDTO(updatedRule));
    }

    /**
     * DELETE /api/v1/automation-rules/{ruleId}
     * Eliminar (soft delete) regla
     */
    @DeleteMapping("/{ruleId}")
    @Operation(summary = "Delete automation rule", description = "Delete an automation rule (soft delete)")
    public ResponseEntity<Void> deleteRule(
        @PathVariable Long ruleId
    ) {
        log.info("DELETE /api/v1/automation-rules/{}", ruleId);

        automationRuleService.deleteRule(ruleId);
        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH /api/v1/automation-rules/{ruleId}/toggle
     * Activar/desactivar regla
     */
    @PatchMapping("/{ruleId}/toggle")
    @Operation(summary = "Toggle automation rule", description = "Enable or disable an automation rule")
    public ResponseEntity<AutomationRuleDTO> toggleRule(
        @PathVariable Long ruleId
    ) {
        log.info("PATCH /api/v1/automation-rules/{}/toggle", ruleId);

        AutomationRule toggledRule = automationRuleService.toggleRule(ruleId);
        return ResponseEntity.ok(mapToDTO(toggledRule));
    }

    /**
     * Convertir Entity a DTO
     */
    private AutomationRuleDTO mapToDTO(AutomationRule rule) {
        return AutomationRuleDTO.builder()
            .ruleId(rule.getRuleId())
            .name(rule.getName())
            .description(rule.getDescription())
            .condition(rule.getCondition())
            .action(rule.getAction())
            .enabled(rule.getEnabled())
            .priority(rule.getPriority())
            .createdAt(rule.getCreatedAt())
            .updatedAt(rule.getUpdatedAt())
            .build();
    }
}
