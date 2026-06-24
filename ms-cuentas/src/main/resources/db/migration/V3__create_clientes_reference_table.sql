CREATE TABLE clientes_reference (
    cliente_id VARCHAR(50)  NOT NULL,
    nombre     VARCHAR(100) NOT NULL,
    estado     BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_clientes_reference PRIMARY KEY (cliente_id)
);
