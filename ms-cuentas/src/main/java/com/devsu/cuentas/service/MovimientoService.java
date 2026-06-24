package com.devsu.cuentas.service;

import com.devsu.cuentas.dto.MovimientoPatchDto;
import com.devsu.cuentas.dto.MovimientoRequestDto;
import com.devsu.cuentas.dto.MovimientoResponseDto;

import java.util.List;

public interface MovimientoService {

    List<MovimientoResponseDto> findAll();

    MovimientoResponseDto findById(Long movimientoId);

    MovimientoResponseDto create(MovimientoRequestDto request);

    MovimientoResponseDto update(Long movimientoId, MovimientoRequestDto request);

    MovimientoResponseDto patch(Long movimientoId, MovimientoPatchDto patch);
}
