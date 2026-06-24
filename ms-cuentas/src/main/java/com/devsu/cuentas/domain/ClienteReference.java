package com.devsu.cuentas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "clientes_reference")
@Getter
@Setter
@NoArgsConstructor
public class ClienteReference {

    @Id
    @Column(name = "cliente_id", length = 50)
    private String clienteId;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "estado", nullable = false)
    private Boolean estado = Boolean.TRUE;

    public ClienteReference(String clienteId, String nombre, Boolean estado) {
        this.clienteId = clienteId;
        this.nombre = nombre;
        this.estado = estado;
    }
}
