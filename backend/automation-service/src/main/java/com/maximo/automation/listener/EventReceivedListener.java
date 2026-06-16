package com.maximo.automation.listener;

import com.maximo.automation.engine.RuleEvaluationEngine;
import com.maximo.shared.domain.Event;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * EventListener: Escucha eventos desde Event Service
 * Cuando Event Service publica EventCreatedEvent, este listener se activa
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EventReceivedListener {

    private final RuleEvaluationEngine ruleEvaluationEngine;

    /**
     * Escuchar evento creado
     * Este método se dispara cuando EventService publica EventCreatedEvent
     */
    @EventListener
    @Async
    public void onEventCreated(Object eventObject) {
        // Obtener el Event del objeto recibido
        if (eventObject instanceof com.maximo.event.service.EventService.EventCreatedEvent) {
            @SuppressWarnings("unchecked")
            com.maximo.event.service.EventService.EventCreatedEvent eventCreatedEvent = 
                (com.maximo.event.service.EventService.EventCreatedEvent) eventObject;
            
            Event event = eventCreatedEvent.event();
            
            log.info("Event received in Automation Service: {}", event.getEventId());
            
            // Evaluar reglas contra este evento
            ruleEvaluationEngine.evaluateRulesForEvent(event);
        }
    }
}
