package com.devsu.cuentas.service;

import com.devsu.cuentas.dto.CuentaPatchDto;
import com.devsu.cuentas.dto.CuentaRequestDto;
import com.devsu.cuentas.dto.CuentaResponseDto;

import java.util.List;

public interface CuentaService {

    List<CuentaResponseDto> findAll();

    CuentaResponseDto findByNumeroCuenta(String numeroCuenta);

    CuentaResponseDto create(CuentaRequestDto request);

    CuentaResponseDto update(String numeroCuenta, CuentaRequestDto request);

    CuentaResponseDto patch(String numeroCuenta, CuentaPatchDto patch);
}
