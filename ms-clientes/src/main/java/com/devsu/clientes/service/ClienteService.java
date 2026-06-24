package com.devsu.clientes.service;

import com.devsu.clientes.dto.ClientePatchDto;
import com.devsu.clientes.dto.ClienteRequestDto;
import com.devsu.clientes.dto.ClienteResponseDto;

import java.util.List;

public interface ClienteService {

    List<ClienteResponseDto> findAll();

    ClienteResponseDto findByClienteId(String clienteId);

    ClienteResponseDto create(ClienteRequestDto request);

    ClienteResponseDto update(String clienteId, ClienteRequestDto request);

    ClienteResponseDto patch(String clienteId, ClientePatchDto patch);

    void delete(String clienteId);
}
