package com.devsu.cuentas.controller;

import com.devsu.cuentas.dto.CuentaPatchDto;
import com.devsu.cuentas.dto.CuentaRequestDto;
import com.devsu.cuentas.dto.CuentaResponseDto;
import com.devsu.cuentas.service.CuentaService;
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
@RequestMapping("/cuentas")
@RequiredArgsConstructor
@Tag(name = "Cuentas", description = "Account management endpoints")
public class CuentaController {

    private final CuentaService cuentaService;

    @GetMapping
    @Operation(summary = "List all accounts")
    public ResponseEntity<List<CuentaResponseDto>> findAll() {
        return ResponseEntity.ok(cuentaService.findAll());
    }

    @GetMapping("/{numeroCuenta}")
    @Operation(summary = "Get account by number")
    public ResponseEntity<CuentaResponseDto> findByNumeroCuenta(@PathVariable("numeroCuenta") String numeroCuenta) {
        return ResponseEntity.ok(cuentaService.findByNumeroCuenta(numeroCuenta));
    }

    @PostMapping
    @Operation(summary = "Create a new account")
    public ResponseEntity<CuentaResponseDto> create(@Valid @RequestBody CuentaRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cuentaService.create(request));
    }

    @PutMapping("/{numeroCuenta}")
    @Operation(summary = "Full update of an account")
    public ResponseEntity<CuentaResponseDto> update(
            @PathVariable("numeroCuenta") String numeroCuenta,
            @Valid @RequestBody CuentaRequestDto request) {
        return ResponseEntity.ok(cuentaService.update(numeroCuenta, request));
    }

    @PatchMapping("/{numeroCuenta}")
    @Operation(summary = "Partial update of an account")
    public ResponseEntity<CuentaResponseDto> patch(
            @PathVariable("numeroCuenta") String numeroCuenta,
            @RequestBody CuentaPatchDto patch) {
        return ResponseEntity.ok(cuentaService.patch(numeroCuenta, patch));
    }
}
