package com.cognitaria.maximo.core.sharedkernel.event;

import com.cognitaria.maximo.core.sharedkernel.domain.DomainEvent;

public interface DomainEventPublisher {

    void publish(DomainEvent event);
}
