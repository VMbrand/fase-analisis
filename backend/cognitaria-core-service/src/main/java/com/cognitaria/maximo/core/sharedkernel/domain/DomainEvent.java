package com.cognitaria.maximo.core.sharedkernel.domain;

import java.time.Instant;

public interface DomainEvent {

    String eventType();

    String aggregateId();

    String correlationId();

    Instant occurredAt();
}
