package com.devsu.cuentas.controller;

import com.devsu.cuentas.dto.MovimientoPatchDto;
import com.devsu.cuentas.dto.MovimientoRequestDto;
import com.devsu.cuentas.dto.MovimientoResponseDto;
import com.devsu.cuentas.service.MovimientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
@Tag(name = "Movimientos", description = "Transaction management endpoints")
public class MovimientoController {

    private final MovimientoService movimientoService;

    @GetMapping
    @Operation(summary = "List all transactions")
    public ResponseEntity<List<MovimientoResponseDto>> findAll() {
        return ResponseEntity.ok(movimientoService.findAll());
    }

    @GetMapping("/{movimientoId}")
    @Operation(summary = "Get transaction by ID")
    public ResponseEntity<MovimientoResponseDto> findById(@PathVariable("movimientoId") Long movimientoId) {
        return ResponseEntity.ok(movimientoService.findById(movimientoId));
    }

    @PostMapping
    @Operation(summary = "Register a new transaction")
    public ResponseEntity<MovimientoResponseDto> create(@Valid @RequestBody MovimientoRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoService.create(request));
    }

    @PutMapping("/{movimientoId}")
    @Operation(summary = "Full update of a transaction")
    public ResponseEntity<MovimientoResponseDto> update(
            @PathVariable("movimientoId") Long movimientoId,
            @Valid @RequestBody MovimientoRequestDto request) {
        return ResponseEntity.ok(movimientoService.update(movimientoId, request));
    }

    @PatchMapping("/{movimientoId}")
    @Operation(summary = "Partial update of a transaction")
    public ResponseEntity<MovimientoResponseDto> patch(
            @PathVariable("movimientoId") Long movimientoId,
            @RequestBody MovimientoPatchDto patch) {
        return ResponseEntity.ok(movimientoService.patch(movimientoId, patch));
    }
}
