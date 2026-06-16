package com.maximo.automation.service;

import com.maximo.automation.dto.AutomationRuleDTO;
import com.maximo.automation.entity.AutomationRule;
import com.maximo.automation.repository.AutomationRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Service: AutomationRuleService
 * Gestión de reglas de automatización
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AutomationRuleService {

    private final AutomationRuleRepository ruleRepository;

    /**
     * Crear nueva regla
     */
    public AutomationRule createRule(AutomationRuleDTO ruleDTO) {
        log.info("Creating automation rule: {}", ruleDTO.getName());

        // TODO: Obtener userId desde autenticación
        Long userId = 1L;

        AutomationRule rule = AutomationRule.builder()
            .userId(userId)
            .name(ruleDTO.getName())
            .description(ruleDTO.getDescription())
            .condition(ruleDTO.getCondition())
            .action(ruleDTO.getAction())
            .enabled(ruleDTO.getEnabled() != null ? ruleDTO.getEnabled() : true)
            .priority(ruleDTO.getPriority() != null ? ruleDTO.getPriority() : 100)
            .build();

        AutomationRule savedRule = ruleRepository.save(rule);
        log.info("Automation rule created: {} (ID: {})", 
            savedRule.getName(), savedRule.getRuleId());

        return savedRule;
    }

    /**
     * Obtener reglas de un usuario
     */
    @Transactional(readOnly = true)
    public List<AutomationRule> getRulesForUser(Long userId) {
        log.debug("Fetching rules for user: {}", userId);
        return ruleRepository.findByUserIdAndEnabledTrueAndDeletedAtIsNullOrderByPriorityAsc(userId);
    }

    /**
     * Obtener todas las reglas activas
     */
    @Transactional(readOnly = true)
    public List<AutomationRule> getAllActiveRules() {
        log.debug("Fetching all active rules");
        return ruleRepository.findAllActiveRules();
    }

    /**
     * Obtener regla específica
     */
    @Transactional(readOnly = true)
    public AutomationRule getRule(Long ruleId) {
        return ruleRepository.findById(ruleId)
            .orElseThrow(() -> new RuleNotFoundException(ruleId));
    }

    /**
     * Actualizar regla
     */
    public AutomationRule updateRule(Long ruleId, AutomationRuleDTO ruleDTO) {
        log.info("Updating automation rule: {}", ruleId);

        AutomationRule rule = getRule(ruleId);

        if (ruleDTO.getName() != null) rule.setName(ruleDTO.getName());
        if (ruleDTO.getDescription() != null) rule.setDescription(ruleDTO.getDescription());
        if (ruleDTO.getCondition() != null) rule.setCondition(ruleDTO.getCondition());
        if (ruleDTO.getAction() != null) rule.setAction(ruleDTO.getAction());
        if (ruleDTO.getEnabled() != null) rule.setEnabled(ruleDTO.getEnabled());
        if (ruleDTO.getPriority() != null) rule.setPriority(ruleDTO.getPriority());

        AutomationRule updatedRule = ruleRepository.save(rule);
        log.info("Automation rule updated: {}", ruleId);

        return updatedRule;
    }

    /**
     * Eliminar (soft delete) regla
     */
    public void deleteRule(Long ruleId) {
        log.info("Deleting automation rule: {}", ruleId);

        AutomationRule rule = getRule(ruleId);
        rule.setDeletedAt(Instant.now());
        ruleRepository.save(rule);

        log.info("Automation rule deleted: {}", ruleId);
    }

    /**
     * Activar/desactivar regla
     */
    public AutomationRule toggleRule(Long ruleId) {
        log.info("Toggling automation rule: {}", ruleId);

        AutomationRule rule = getRule(ruleId);
        rule.setEnabled(!rule.getEnabled());

        AutomationRule updatedRule = ruleRepository.save(rule);
        log.info("Automation rule toggled: {} (enabled: {})", ruleId, updatedRule.getEnabled());

        return updatedRule;
    }

    /**
     * Excepción custom
     */
    public static class RuleNotFoundException extends RuntimeException {
        public RuleNotFoundException(Long ruleId) {
            super("Automation rule not found: " + ruleId);
        }
    }
}
