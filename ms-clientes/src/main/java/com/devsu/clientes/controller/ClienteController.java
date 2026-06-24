package com.devsu.clientes.controller;

import com.devsu.clientes.dto.ClientePatchDto;
import com.devsu.clientes.dto.ClienteRequestDto;
import com.devsu.clientes.dto.ClienteResponseDto;
import com.devsu.clientes.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/clientes")
@RequiredArgsConstructor
@Tag(name = "Clientes", description = "Customer management endpoints")
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    @Operation(summary = "List all customers")
    public ResponseEntity<List<ClienteResponseDto>> findAll() {
        return ResponseEntity.ok(clienteService.findAll());
    }

    @GetMapping("/{clienteId}")
    @Operation(summary = "Get customer by clienteId")
    public ResponseEntity<ClienteResponseDto> findByClienteId(@PathVariable("clienteId") String clienteId) {
        return ResponseEntity.ok(clienteService.findByClienteId(clienteId));
    }

    @PostMapping
    @Operation(summary = "Create a new customer")
    public ResponseEntity<ClienteResponseDto> create(@Valid @RequestBody ClienteRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.create(request));
    }

    @PutMapping("/{clienteId}")
    @Operation(summary = "Full update of a customer")
    public ResponseEntity<ClienteResponseDto> update(
            @PathVariable("clienteId") String clienteId,
            @Valid @RequestBody ClienteRequestDto request) {
        return ResponseEntity.ok(clienteService.update(clienteId, request));
    }

    @PatchMapping("/{clienteId}")
    @Operation(summary = "Partial update of a customer")
    public ResponseEntity<ClienteResponseDto> patch(
            @PathVariable("clienteId") String clienteId,
            @RequestBody ClientePatchDto patch) {
        return ResponseEntity.ok(clienteService.patch(clienteId, patch));
    }

    @DeleteMapping("/{clienteId}")
    @Operation(summary = "Delete a customer")
    public ResponseEntity<Void> delete(@PathVariable("clienteId") String clienteId) {
        clienteService.delete(clienteId);
        return ResponseEntity.noContent().build();
    }
}
