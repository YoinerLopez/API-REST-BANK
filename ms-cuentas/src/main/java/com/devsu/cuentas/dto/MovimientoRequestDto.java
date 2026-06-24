package com.devsu.cuentas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoRequestDto {

    private LocalDate fecha;

    @NotBlank
    private String tipoMovimiento;

    @NotNull
    private BigDecimal valor;

    @NotBlank
    private String numeroCuenta;
}
