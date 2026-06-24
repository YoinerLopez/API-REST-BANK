package com.devsu.clientes.service.impl;

import com.devsu.clientes.domain.Cliente;
import com.devsu.clientes.dto.ClientePatchDto;
import com.devsu.clientes.dto.ClienteRequestDto;
import com.devsu.clientes.dto.ClienteResponseDto;
import com.devsu.clientes.exception.ClienteAlreadyExistsException;
import com.devsu.clientes.exception.ResourceNotFoundException;
import com.devsu.clientes.mapper.ClienteMapper;
import com.devsu.clientes.messaging.CustomerEventDto;
import com.devsu.clientes.messaging.CustomerEventPublisher;
import com.devsu.clientes.repository.ClienteRepository;
import com.devsu.clientes.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final CustomerEventPublisher eventPublisher;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<ClienteResponseDto> findAll() {
        return clienteRepository.findAll()
                .stream()
                .map(clienteMapper::toResponseDto)
                .toList();
    }

    @Override
    public ClienteResponseDto findByClienteId(String clienteId) {
        return clienteMapper.toResponseDto(findOrThrow(clienteId));
    }

    @Override
    @Transactional
    public ClienteResponseDto create(ClienteRequestDto request) {
        if (clienteRepository.existsByClienteId(request.getClienteId())) {
            throw new ClienteAlreadyExistsException("clienteId", request.getClienteId());
        }
        if (clienteRepository.existsById(request.getIdentificacion())) {
            throw new ClienteAlreadyExistsException("identificacion", request.getIdentificacion());
        }

        Cliente cliente = clienteMapper.toEntity(request);
        cliente.setContrasena(passwordEncoder.encode(request.getContrasena()));

        Cliente saved = clienteRepository.save(cliente);

        eventPublisher.publish(CustomerEventDto.builder()
                .eventType(CustomerEventDto.EventType.CREATED)
                .clienteId(saved.getClienteId())
                .nombre(saved.getNombre())
                .estado(saved.getEstado())
                .build());

        return clienteMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public ClienteResponseDto update(String clienteId, ClienteRequestDto request) {
        Cliente existing = findOrThrow(clienteId);
        clienteMapper.updateFromRequest(request, existing);
        existing.setContrasena(passwordEncoder.encode(request.getContrasena()));
        Cliente saved = clienteRepository.save(existing);

        eventPublisher.publish(CustomerEventDto.builder()
                .eventType(CustomerEventDto.EventType.UPDATED)
                .clienteId(saved.getClienteId())
                .nombre(saved.getNombre())
                .estado(saved.getEstado())
                .build());

        return clienteMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public ClienteResponseDto patch(String clienteId, ClientePatchDto patch) {
        Cliente existing = findOrThrow(clienteId);
        clienteMapper.patchFromDto(patch, existing);

        if (patch.getContrasena() != null && !patch.getContrasena().isBlank()) {
            existing.setContrasena(passwordEncoder.encode(patch.getContrasena()));
        }

        Cliente saved = clienteRepository.save(existing);

        eventPublisher.publish(CustomerEventDto.builder()
                .eventType(CustomerEventDto.EventType.UPDATED)
                .clienteId(saved.getClienteId())
                .nombre(saved.getNombre())
                .estado(saved.getEstado())
                .build());

        return clienteMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public void delete(String clienteId) {
        Cliente existing = findOrThrow(clienteId);
        clienteRepository.delete(existing);

        eventPublisher.publish(CustomerEventDto.builder()
                .eventType(CustomerEventDto.EventType.DELETED)
                .clienteId(existing.getClienteId())
                .nombre(existing.getNombre())
                .estado(Boolean.FALSE)
                .build());
    }

    private Cliente findOrThrow(String clienteId) {
        return clienteRepository.findByClienteId(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "clienteId", clienteId));
    }
}
