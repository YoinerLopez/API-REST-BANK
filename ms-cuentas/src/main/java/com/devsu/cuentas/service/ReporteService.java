package com.devsu.cuentas.service;

import com.devsu.cuentas.dto.ReporteDto;

import java.time.LocalDate;
import java.util.List;

public interface ReporteService {

    List<ReporteDto> getReporte(String clienteId, LocalDate fechaInicio, LocalDate fechaFin);
}
