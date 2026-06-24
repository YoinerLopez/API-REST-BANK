package com.devsu.cuentas.mapper;

import com.devsu.cuentas.domain.Movimiento;
import com.devsu.cuentas.dto.MovimientoResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface MovimientoMapper {

    @Mapping(source = "cuenta.numeroCuenta", target = "numeroCuenta")
    MovimientoResponseDto toResponseDto(Movimiento entity);
}
