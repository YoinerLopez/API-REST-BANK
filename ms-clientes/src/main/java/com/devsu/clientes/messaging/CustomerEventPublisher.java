package com.devsu.clientes.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomerEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public void publish(CustomerEventDto event) {
        applicationEventPublisher.publishEvent(event);
    }
}
