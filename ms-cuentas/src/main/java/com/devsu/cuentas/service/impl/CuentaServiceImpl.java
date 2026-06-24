package com.devsu.cuentas.service.impl;

import com.devsu.cuentas.domain.Cuenta;
import com.devsu.cuentas.dto.CuentaPatchDto;
import com.devsu.cuentas.dto.CuentaRequestDto;
import com.devsu.cuentas.dto.CuentaResponseDto;
import com.devsu.cuentas.exception.CuentaAlreadyExistsException;
import com.devsu.cuentas.exception.ResourceNotFoundException;
import com.devsu.cuentas.mapper.CuentaMapper;
import com.devsu.cuentas.repository.CuentaRepository;
import com.devsu.cuentas.service.CuentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CuentaServiceImpl implements CuentaService {

    private final CuentaRepository cuentaRepository;
    private final CuentaMapper cuentaMapper;

    @Override
    public List<CuentaResponseDto> findAll() {
        return cuentaRepository.findAll()
                .stream()
                .map(cuentaMapper::toResponseDto)
                .toList();
    }

    @Override
    public CuentaResponseDto findByNumeroCuenta(String numeroCuenta) {
        return cuentaMapper.toResponseDto(findOrThrow(numeroCuenta));
    }

    @Override
    @Transactional
    public CuentaResponseDto create(CuentaRequestDto request) {
        if (cuentaRepository.existsByNumeroCuenta(request.getNumeroCuenta())) {
            throw new CuentaAlreadyExistsException(request.getNumeroCuenta());
        }
        Cuenta cuenta = cuentaMapper.toEntity(request);
        cuenta.setSaldoDisponible(request.getSaldoInicial());
        return cuentaMapper.toResponseDto(cuentaRepository.save(cuenta));
    }

    @Override
    @Transactional
    public CuentaResponseDto update(String numeroCuenta, CuentaRequestDto request) {
        Cuenta existing = findOrThrow(numeroCuenta);
        cuentaMapper.updateFromRequest(request, existing);
        return cuentaMapper.toResponseDto(cuentaRepository.save(existing));
    }

    @Override
    @Transactional
    public CuentaResponseDto patch(String numeroCuenta, CuentaPatchDto patch) {
        Cuenta existing = findOrThrow(numeroCuenta);
        cuentaMapper.patchFromDto(patch, existing);
        return cuentaMapper.toResponseDto(cuentaRepository.save(existing));
    }

    private Cuenta findOrThrow(String numeroCuenta) {
        return cuentaRepository.findById(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta", "numeroCuenta", numeroCuenta));
    }
}
