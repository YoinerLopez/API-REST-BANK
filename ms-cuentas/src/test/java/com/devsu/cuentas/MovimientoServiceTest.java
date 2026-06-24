package com.devsu.cuentas;

import com.devsu.cuentas.domain.Cuenta;
import com.devsu.cuentas.domain.Movimiento;
import com.devsu.cuentas.dto.MovimientoRequestDto;
import com.devsu.cuentas.dto.MovimientoResponseDto;
import com.devsu.cuentas.exception.ResourceNotFoundException;
import com.devsu.cuentas.exception.SaldoInsuficienteException;
import com.devsu.cuentas.mapper.MovimientoMapper;
import com.devsu.cuentas.repository.CuentaRepository;
import com.devsu.cuentas.repository.MovimientoRepository;
import com.devsu.cuentas.service.impl.MovimientoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

    @Mock private MovimientoRepository movimientoRepository;
    @Mock private CuentaRepository cuentaRepository;
    @Mock private MovimientoMapper movimientoMapper;

    @InjectMocks
    private MovimientoServiceImpl movimientoService;

    private Cuenta cuenta;

    @BeforeEach
    void setUp() {
        cuenta = new Cuenta();
        cuenta.setNumeroCuenta("478758");
        cuenta.setTipoCuenta("Ahorros");
        cuenta.setSaldoInicial(new BigDecimal("2000.00"));
        cuenta.setSaldoDisponible(new BigDecimal("2000.00"));
        cuenta.setEstado(Boolean.TRUE);
        cuenta.setClienteId("jose-lema");
    }

    // --- deposito ---

    @Test
    void create_deposito_actualizaSaldoDisponible() {
        MovimientoRequestDto request = MovimientoRequestDto.builder()
                .numeroCuenta("478758")
                .tipoMovimiento("Depósito")
                .valor(new BigDecimal("500.00"))
                .build();

        Movimiento saved = new Movimiento();
        saved.setMovimientoId(1L);
        saved.setSaldo(new BigDecimal("2500.00"));
        saved.setCuenta(cuenta);

        when(cuentaRepository.findById("478758")).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.save(any())).thenReturn(saved);
        when(movimientoMapper.toResponseDto(saved))
                .thenReturn(MovimientoResponseDto.builder().movimientoId(1L).saldo(new BigDecimal("2500.00")).build());

        MovimientoResponseDto result = movimientoService.create(request);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("2500.00");
        assertThat(result.getSaldo()).isEqualByComparingTo("2500.00");
        verify(cuentaRepository).save(cuenta);
    }

    // --- retiro ---

    @Test
    void create_retiro_actualizaSaldoDisponible() {
        MovimientoRequestDto request = MovimientoRequestDto.builder()
                .numeroCuenta("478758")
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("-575.00"))
                .build();

        Movimiento saved = new Movimiento();
        saved.setSaldo(new BigDecimal("1425.00"));
        saved.setCuenta(cuenta);

        when(cuentaRepository.findById("478758")).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.save(any())).thenReturn(saved);
        when(movimientoMapper.toResponseDto(saved))
                .thenReturn(MovimientoResponseDto.builder().saldo(new BigDecimal("1425.00")).build());

        movimientoService.create(request);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("1425.00");
    }

    @Test
    void create_retiroExactoAlSaldo_permiteCeroResultado() {
        cuenta.setSaldoDisponible(new BigDecimal("100.00"));

        MovimientoRequestDto request = MovimientoRequestDto.builder()
                .numeroCuenta("478758")
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("-100.00"))
                .build();

        Movimiento saved = new Movimiento();
        saved.setSaldo(BigDecimal.ZERO);
        saved.setCuenta(cuenta);

        when(cuentaRepository.findById("478758")).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.save(any())).thenReturn(saved);
        when(movimientoMapper.toResponseDto(saved))
                .thenReturn(MovimientoResponseDto.builder().saldo(BigDecimal.ZERO).build());

        movimientoService.create(request);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("0.00");
    }

    // --- saldo insuficiente ---

    @Test
    void create_whenSaldoInsuficiente_throwsSaldoInsuficienteException() {
        MovimientoRequestDto request = MovimientoRequestDto.builder()
                .numeroCuenta("478758")
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("-9999.00"))
                .build();

        when(cuentaRepository.findById("478758")).thenReturn(Optional.of(cuenta));

        assertThatThrownBy(() -> movimientoService.create(request))
                .isInstanceOf(SaldoInsuficienteException.class)
                .hasMessage("Saldo no disponible");

        verify(movimientoRepository, never()).save(any());
    }

    // --- cuenta no encontrada ---

    @Test
    void create_whenCuentaNotFound_throwsResourceNotFoundException() {
        MovimientoRequestDto request = MovimientoRequestDto.builder()
                .numeroCuenta("999999")
                .tipoMovimiento("Depósito")
                .valor(new BigDecimal("100.00"))
                .build();

        when(cuentaRepository.findById("999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movimientoService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Cuenta");

        verify(movimientoRepository, never()).save(any());
    }

    // --- concurrencia: optimistic lock ---

    @Test
    void create_whenCuentaModificadaConcurrentemente_propagatesOptimisticLockException() {
        // Simula: dos threads leen la misma Cuenta, el segundo falla al guardar
        // porque el @Version ya fue incrementado por el primero
        MovimientoRequestDto request = MovimientoRequestDto.builder()
                .numeroCuenta("478758")
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("-100.00"))
                .build();

        when(cuentaRepository.findById("478758")).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.save(cuenta)).thenThrow(new OptimisticLockingFailureException("stale version"));

        // La excepción sube — GlobalExceptionHandler la convierte en 409
        assertThatThrownBy(() -> movimientoService.create(request))
                .isInstanceOf(OptimisticLockingFailureException.class);

        verify(movimientoRepository, never()).save(any());
    }
}
