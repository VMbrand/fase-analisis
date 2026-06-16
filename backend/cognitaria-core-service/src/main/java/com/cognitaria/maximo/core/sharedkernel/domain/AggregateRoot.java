package com.cognitaria.maximo.core.sharedkernel.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class AggregateRoot<ID extends EntityId<?>> {

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    public abstract ID id();

    protected final void registerEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    public final List<DomainEvent> domainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public final void clearDomainEvents() {
        domainEvents.clear();
    }
}
