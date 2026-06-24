package com.devsu.clientes.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClienteResponseDto {

    private String identificacion;
    private String clienteId;
    private String nombre;
    private String genero;
    private Integer edad;
    private String direccion;
    private String telefono;
    private Boolean estado;
}
