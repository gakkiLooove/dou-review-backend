package com.doureview.events;

public interface DomainEventPublisher {

    void publishAfterCommit(DomainEvent event);
}
