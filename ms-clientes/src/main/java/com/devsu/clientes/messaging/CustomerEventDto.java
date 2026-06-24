package com.devsu.clientes.messaging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerEventDto {

    public enum EventType { CREATED, UPDATED, DELETED }

    private EventType eventType;
    private String clienteId;
    private String nombre;
    private Boolean estado;
}
