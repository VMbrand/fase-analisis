package com.maximo.automation.repository;

import com.maximo.automation.entity.RuleExecution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository: RuleExecutionRepository
 */
@Repository
public interface RuleExecutionRepository extends JpaRepository<RuleExecution, Long> {

    /**
     * Obtener historial de ejecuciones de una regla
     */
    Page<RuleExecution> findByRuleIdOrderByExecutedAtDesc(Long ruleId, Pageable pageable);

    /**
     * Obtener historial por evento
     */
    Page<RuleExecution> findByEventIdOrderByExecutedAtDesc(String eventId, Pageable pageable);
}
