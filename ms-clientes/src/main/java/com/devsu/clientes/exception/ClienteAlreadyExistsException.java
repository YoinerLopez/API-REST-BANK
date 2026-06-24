package com.devsu.clientes.exception;

public class ClienteAlreadyExistsException extends RuntimeException {

    public ClienteAlreadyExistsException(String field, Object value) {
        super(String.format("Cliente ya existe con %s: '%s'", field, value));
    }
}
