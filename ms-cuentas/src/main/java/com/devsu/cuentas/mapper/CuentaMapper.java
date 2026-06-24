package com.devsu.cuentas.mapper;

import com.devsu.cuentas.domain.Cuenta;
import com.devsu.cuentas.dto.CuentaPatchDto;
import com.devsu.cuentas.dto.CuentaRequestDto;
import com.devsu.cuentas.dto.CuentaResponseDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper
public interface CuentaMapper {

    @Mapping(target = "saldoDisponible", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "movimientos", ignore = true)
    Cuenta toEntity(CuentaRequestDto dto);

    CuentaResponseDto toResponseDto(Cuenta entity);

    @Mapping(target = "numeroCuenta", ignore = true)
    @Mapping(target = "saldoDisponible", ignore = true)
    @Mapping(target = "saldoInicial", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "movimientos", ignore = true)
    void updateFromRequest(CuentaRequestDto dto, @MappingTarget Cuenta entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "numeroCuenta", ignore = true)
    @Mapping(target = "saldoDisponible", ignore = true)
    @Mapping(target = "saldoInicial", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "movimientos", ignore = true)
    void patchFromDto(CuentaPatchDto dto, @MappingTarget Cuenta entity);
}
