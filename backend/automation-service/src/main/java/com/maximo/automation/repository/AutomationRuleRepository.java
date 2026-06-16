package com.maximo.automation.repository;

import com.maximo.automation.entity.AutomationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository: AutomationRuleRepository
 */
@Repository
public interface AutomationRuleRepository extends JpaRepository<AutomationRule, Long> {

    /**
     * Obtener todas las reglas activas para un usuario
     */
    List<AutomationRule> findByUserIdAndEnabledTrueAndDeletedAtIsNullOrderByPriorityAsc(Long userId);

    /**
     * Obtener todas las reglas activas del sistema
     */
    @Query("SELECT r FROM AutomationRule r WHERE r.enabled = true AND r.deletedAt IS NULL " +
           "ORDER BY r.priority ASC, r.ruleId ASC")
    List<AutomationRule> findAllActiveRules();

    /**
     * Contar reglas activas de un usuario
     */
    long countByUserIdAndEnabledTrueAndDeletedAtIsNull(Long userId);
}
