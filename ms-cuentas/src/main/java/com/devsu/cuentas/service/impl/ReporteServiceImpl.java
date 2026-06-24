package com.devsu.cuentas.service.impl;

import com.devsu.cuentas.domain.Movimiento;
import com.devsu.cuentas.dto.ReporteDto;
import com.devsu.cuentas.repository.ClienteReferenceRepository;
import com.devsu.cuentas.repository.MovimientoRepository;
import com.devsu.cuentas.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteServiceImpl implements ReporteService {

    private final MovimientoRepository movimientoRepository;
    private final ClienteReferenceRepository clienteReferenceRepository;

    @Override
    public List<ReporteDto> getReporte(String clienteId, LocalDate fechaInicio, LocalDate fechaFin) {
        String clienteNombre = clienteReferenceRepository.findById(clienteId)
                .map(ref -> ref.getNombre())
                .orElse(clienteId);

        List<Movimiento> movimientos = movimientoRepository
                .findByClienteIdAndFechaBetween(clienteId, fechaInicio, fechaFin);

        return movimientos.stream()
                .map(m -> ReporteDto.builder()
                        .fecha(m.getFecha())
                        .cliente(clienteNombre)
                        .numeroCuenta(m.getCuenta().getNumeroCuenta())
                        .tipo(m.getCuenta().getTipoCuenta())
                        .saldoInicial(m.getCuenta().getSaldoInicial())
                        .estado(m.getCuenta().getEstado())
                        .movimiento(m.getValor())
                        .saldoDisponible(m.getSaldo())
                        .build())
                .toList();
    }
}
