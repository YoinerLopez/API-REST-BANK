package com.devsu.cuentas.repository;

import com.devsu.cuentas.domain.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByCuentaNumeroCuenta(String numeroCuenta);

    @Query("""
            SELECT m FROM Movimiento m
            JOIN m.cuenta c
            WHERE c.clienteId = :clienteId
              AND m.fecha BETWEEN :fechaInicio AND :fechaFin
            ORDER BY m.fecha ASC
            """)
    List<Movimiento> findByClienteIdAndFechaBetween(
            @Param("clienteId") String clienteId,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin
    );
}
