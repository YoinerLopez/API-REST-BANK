package com.devsu.cuentas.messaging;

import com.devsu.cuentas.domain.ClienteReference;
import com.devsu.cuentas.domain.Cuenta;
import com.devsu.cuentas.repository.ClienteReferenceRepository;
import com.devsu.cuentas.repository.CuentaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerEventConsumer {

    private final ClienteReferenceRepository clienteReferenceRepository;
    private final CuentaRepository cuentaRepository;

    @KafkaListener(topics = "${kafka.topics.customer-events}", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void consume(CustomerEventDto event) {
        log.info("Received customer event: type={}, clienteId={}", event.getEventType(), event.getClienteId());

        switch (event.getEventType()) {
            case CREATED -> handleCreated(event);
            case UPDATED -> handleUpdated(event);
            case DELETED -> handleDeleted(event);
        }
    }

    private void handleCreated(CustomerEventDto event) {
        ClienteReference ref = new ClienteReference(event.getClienteId(), event.getNombre(), event.getEstado());
        clienteReferenceRepository.save(ref);
    }

    private void handleUpdated(CustomerEventDto event) {
        clienteReferenceRepository.findById(event.getClienteId()).ifPresent(ref -> {
            ref.setNombre(event.getNombre());
            ref.setEstado(event.getEstado());
            clienteReferenceRepository.save(ref);
        });
    }

    private void handleDeleted(CustomerEventDto event) {
        clienteReferenceRepository.findById(event.getClienteId()).ifPresent(ref -> {
            ref.setEstado(Boolean.FALSE);
            clienteReferenceRepository.save(ref);
        });

        List<Cuenta> cuentas = cuentaRepository.findByClienteId(event.getClienteId());
        cuentas.forEach(c -> c.setEstado(Boolean.FALSE));
        cuentaRepository.saveAll(cuentas);
    }
}
