package com.devsu.cuentas.service.impl;

import com.devsu.cuentas.domain.Cuenta;
import com.devsu.cuentas.domain.Movimiento;
import com.devsu.cuentas.dto.MovimientoPatchDto;
import com.devsu.cuentas.dto.MovimientoRequestDto;
import com.devsu.cuentas.dto.MovimientoResponseDto;
import com.devsu.cuentas.exception.ResourceNotFoundException;
import com.devsu.cuentas.exception.SaldoInsuficienteException;
import com.devsu.cuentas.mapper.MovimientoMapper;
import com.devsu.cuentas.repository.CuentaRepository;
import com.devsu.cuentas.repository.MovimientoRepository;
import com.devsu.cuentas.service.MovimientoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovimientoServiceImpl implements MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;
    private final MovimientoMapper movimientoMapper;

    @Override
    public List<MovimientoResponseDto> findAll() {
        return movimientoRepository.findAll()
                .stream()
                .map(movimientoMapper::toResponseDto)
                .toList();
    }

    @Override
    public MovimientoResponseDto findById(Long movimientoId) {
        return movimientoMapper.toResponseDto(findOrThrow(movimientoId));
    }

    @Override
    @Transactional
    public MovimientoResponseDto create(MovimientoRequestDto request) {
        Cuenta cuenta = cuentaRepository.findById(request.getNumeroCuenta())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta", "numeroCuenta", request.getNumeroCuenta()));

        BigDecimal nuevoSaldo = cuenta.getSaldoDisponible().add(request.getValor());
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoInsuficienteException();
        }

        cuenta.setSaldoDisponible(nuevoSaldo);
        cuentaRepository.save(cuenta);

        Movimiento movimiento = new Movimiento();
        movimiento.setFecha(request.getFecha() != null ? request.getFecha() : LocalDate.now());
        movimiento.setTipoMovimiento(request.getTipoMovimiento());
        movimiento.setValor(request.getValor());
        movimiento.setSaldo(nuevoSaldo);
        movimiento.setCuenta(cuenta);

        return movimientoMapper.toResponseDto(movimientoRepository.save(movimiento));
    }

    @Override
    @Transactional
    public MovimientoResponseDto update(Long movimientoId, MovimientoRequestDto request) {
        Movimiento existing = findOrThrow(movimientoId);

        BigDecimal saldoSinEste = existing.getCuenta().getSaldoDisponible()
                .subtract(existing.getValor());
        BigDecimal nuevoSaldo = saldoSinEste.add(request.getValor());

        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoInsuficienteException();
        }

        existing.getCuenta().setSaldoDisponible(nuevoSaldo);
        cuentaRepository.save(existing.getCuenta());

        existing.setFecha(request.getFecha() != null ? request.getFecha() : existing.getFecha());
        existing.setTipoMovimiento(request.getTipoMovimiento());
        existing.setValor(request.getValor());
        existing.setSaldo(nuevoSaldo);

        return movimientoMapper.toResponseDto(movimientoRepository.save(existing));
    }

    @Override
    @Transactional
    public MovimientoResponseDto patch(Long movimientoId, MovimientoPatchDto patch) {
        Movimiento existing = findOrThrow(movimientoId);

        if (patch.getValor() != null) {
            BigDecimal saldoSinEste = existing.getCuenta().getSaldoDisponible()
                    .subtract(existing.getValor());
            BigDecimal nuevoSaldo = saldoSinEste.add(patch.getValor());

            if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
                throw new SaldoInsuficienteException();
            }

            existing.getCuenta().setSaldoDisponible(nuevoSaldo);
            cuentaRepository.save(existing.getCuenta());
            existing.setValor(patch.getValor());
            existing.setSaldo(nuevoSaldo);
        }

        if (patch.getFecha() != null) existing.setFecha(patch.getFecha());
        if (patch.getTipoMovimiento() != null) existing.setTipoMovimiento(patch.getTipoMovimiento());

        return movimientoMapper.toResponseDto(movimientoRepository.save(existing));
    }

    private Movimiento findOrThrow(Long id) {
        return movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento", "movimientoId", id));
    }
}
