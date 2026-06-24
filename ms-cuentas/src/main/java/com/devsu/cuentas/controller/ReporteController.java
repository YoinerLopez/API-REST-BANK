package com.devsu.cuentas.controller;

import com.devsu.cuentas.dto.ReporteDto;
import com.devsu.cuentas.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
@Tag(name = "Reportes", description = "Account statement report endpoints")
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping
    @Operation(summary = "Get account statement by customer and date range")
    public ResponseEntity<List<ReporteDto>> getReporte(
            @Parameter(description = "Fecha inicio (yyyy-MM-dd)")
            @RequestParam("fechaInicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @Parameter(description = "Fecha fin (yyyy-MM-dd)")
            @RequestParam("fechaFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @Parameter(description = "ID del cliente")
            @RequestParam("clienteId") String clienteId) {
        return ResponseEntity.ok(reporteService.getReporte(clienteId, fechaInicio, fechaFin));
    }
}
