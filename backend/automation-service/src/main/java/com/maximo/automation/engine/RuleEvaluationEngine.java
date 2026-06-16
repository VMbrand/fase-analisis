package com.maximo.automation.engine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.maximo.automation.entity.AutomationRule;
import com.maximo.automation.entity.RuleExecution;
import com.maximo.automation.repository.AutomationRuleRepository;
import com.maximo.automation.repository.RuleExecutionRepository;
import com.maximo.shared.domain.Event;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Motor de evaluación de reglas
 * 
 * Flujo:
 * 1. Recibe evento
 * 2. Carga todas las reglas activas
 * 3. Para cada regla:
 *    a. Evalúa condición (event type, device id, SpEL expression)
 *    b. Si cumple → ejecuta acción
 *    c. Registra ejecución en BD
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RuleEvaluationEngine {

    private final AutomationRuleRepository ruleRepository;
    private final RuleExecutionRepository executionRepository;
    private final ActionExecutor actionExecutor;
    private final ObjectMapper objectMapper;
    private final ExpressionParser expressionParser = new SpelExpressionParser();

    /**
     * Evaluar todas las reglas activas contra un evento
     */
    public void evaluateRulesForEvent(Event event) {
        log.info("Evaluating rules for event: {}", event.getEventId());

        List<AutomationRule> activeRules = ruleRepository.findAllActiveRules();

        for (AutomationRule rule : activeRules) {
            evaluateSingleRule(rule, event);
        }
    }

    /**
     * Evaluar una regla específica contra un evento
     */
    private void evaluateSingleRule(AutomationRule rule, Event event) {
        log.debug("Evaluating rule {} against event {}", rule.getRuleId(), event.getEventId());

        try {
            // Parsear condición
            JsonNode conditionNode = objectMapper.readTree(rule.getCondition());

            // 1. Validar eventType
            String requiredEventType = conditionNode.path("eventType").asText();
            if (!requiredEventType.isEmpty() && !event.getEventType().equals(requiredEventType)) {
                logSkipped(rule, event, "Event type mismatch");
                return;
            }

            // 2. Validar deviceId (opcional)
            String requiredDeviceId = conditionNode.path("deviceId").asText();
            if (!requiredDeviceId.isEmpty() && !event.getDeviceId().equals(requiredDeviceId)) {
                logSkipped(rule, event, "Device ID mismatch");
                return;
            }

            // 3. Evaluar expresión SpEL (opcional)
            String expressionStr = conditionNode.path("expression").asText();
            if (!expressionStr.isEmpty()) {
                if (!evaluateExpression(expressionStr, event)) {
                    logSkipped(rule, event, "Expression evaluated to false");
                    return;
                }
            }

            // ✅ Todas las condiciones cumplidas → ejecutar acción
            executeRuleAction(rule, event);

        } catch (Exception ex) {
            log.error("Error evaluating rule {}: {}", rule.getRuleId(), ex.getMessage(), ex);
            logFailure(rule, event, ex.getMessage());
        }
    }

    /**
     * Evaluar expresión SpEL contra evento
     * Contexto disponible:
     * - event.eventType
     * - event.deviceId
     * - event.payload (mapa)
     * - event.metadata (mapa)
     */
    private boolean evaluateExpression(String expressionStr, Event event) {
        try {
            log.debug("Evaluating SpEL: {}", expressionStr);

            // Parsear payload y metadata como mapas
            Map<String, Object> payloadMap = parseJsonToMap(event.getPayload());
            Map<String, Object> metadataMap = parseJsonToMap(event.getMetadata());

            // Crear contexto de evaluación
            EvaluationContext context = new StandardEvaluationContext();
            context.setVariable("eventType", event.getEventType());
            context.setVariable("deviceId", event.getDeviceId());
            context.setVariable("payload", payloadMap);
            context.setVariable("metadata", metadataMap);

            // Evaluar expresión
            Expression expr = expressionParser.parseExpression(expressionStr);
            Object result = expr.getValue(context);

            // Convertir resultado a boolean
            if (result instanceof Boolean) {
                return (Boolean) result;
            } else if (result instanceof Number) {
                return ((Number) result).intValue() != 0;
            } else if (result instanceof String) {
                return !((String) result).isEmpty();
            } else {
                return result != null;
            }

        } catch (Exception ex) {
            log.error("SpEL evaluation failed: {}", ex.getMessage());
            throw new RuntimeException("SpEL evaluation error: " + ex.getMessage());
        }
    }

    /**
     * Ejecutar acción de la regla
     */
    private void executeRuleAction(AutomationRule rule, Event event) {
        log.info("Executing action for rule {}", rule.getRuleId());

        try {
            JsonNode actionNode = objectMapper.readTree(rule.getAction());
            String actionType = actionNode.path("type").asText();

            // Delegar a ActionExecutor según tipo
            String result = actionExecutor.execute(actionType, actionNode, event);

            // Registrar éxito
            RuleExecution execution = RuleExecution.builder()
                .ruleId(rule.getRuleId())
                .eventId(event.getEventId())
                .status(RuleExecution.ExecutionStatus.SUCCESS)
                .result(result)
                .build();

            executionRepository.save(execution);
            log.info("Rule {} executed successfully", rule.getRuleId());

        } catch (Exception ex) {
            logFailure(rule, event, ex.getMessage());
        }
    }

    /**
     * Registrar ejecución saltada
     */
    private void logSkipped(AutomationRule rule, Event event, String reason) {
        log.debug("Rule {} skipped: {}", rule.getRuleId(), reason);

        RuleExecution execution = RuleExecution.builder()
            .ruleId(rule.getRuleId())
            .eventId(event.getEventId())
            .status(RuleExecution.ExecutionStatus.SKIPPED)
            .result(reason)
            .build();

        executionRepository.save(execution);
    }

    /**
     * Registrar ejecución fallida
     */
    private void logFailure(AutomationRule rule, Event event, String errorMessage) {
        log.error("Rule {} failed: {}", rule.getRuleId(), errorMessage);

        RuleExecution execution = RuleExecution.builder()
            .ruleId(rule.getRuleId())
            .eventId(event.getEventId())
            .status(RuleExecution.ExecutionStatus.FAILED)
            .errorMessage(errorMessage)
            .build();

        executionRepository.save(execution);
    }

    /**
     * Parsear JSON string a Map
     */
    private Map<String, Object> parseJsonToMap(String json) {
        if (json == null || json.isEmpty()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (Exception ex) {
            log.warn("Failed to parse JSON: {}", json);
            return new HashMap<>();
        }
    }
}
