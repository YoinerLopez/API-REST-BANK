package com.devsu.cuentas.exception;

public class CuentaAlreadyExistsException extends RuntimeException {

    public CuentaAlreadyExistsException(String numeroCuenta) {
        super(String.format("Cuenta ya existe con numeroCuenta: '%s'", numeroCuenta));
    }
}
