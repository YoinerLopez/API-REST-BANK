package com.devsu.clientes.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerKafkaRelay {

    private final KafkaTemplate<String, CustomerEventDto> kafkaTemplate;

    @Value("${kafka.topics.customer-events}")
    private String topic;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void relay(CustomerEventDto event) {
        log.info("DB committed — publishing to Kafka: type={}, clienteId={}",
                event.getEventType(), event.getClienteId());
        kafkaTemplate.send(topic, event.getClienteId(), event);
    }
}
