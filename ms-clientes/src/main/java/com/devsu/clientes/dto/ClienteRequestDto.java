package com.devsu.clientes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClienteRequestDto {

    @NotBlank
    private String identificacion;

    @NotBlank
    private String clienteId;

    @NotBlank
    private String nombre;

    private String genero;

    @Positive
    private Integer edad;

    private String direccion;

    private String telefono;

    @NotBlank
    private String contrasena;

    @NotNull
    private Boolean estado;
}
