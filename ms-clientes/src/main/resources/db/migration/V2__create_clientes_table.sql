CREATE TABLE clientes (
    identificacion VARCHAR(20)  NOT NULL,
    cliente_id     VARCHAR(50)  NOT NULL,
    contrasena     VARCHAR(255) NOT NULL,
    estado         BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_clientes        PRIMARY KEY (identificacion),
    CONSTRAINT fk_clientes_personas FOREIGN KEY (identificacion)
        REFERENCES personas (identificacion)
        ON DELETE CASCADE,
    CONSTRAINT uq_clientes_cliente_id UNIQUE (cliente_id)
);
