package com.devsu.cuentas.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuentaPatchDto {

    private String tipoCuenta;
    private Boolean estado;
    private String clienteId;
}
