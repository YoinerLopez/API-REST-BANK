CREATE TABLE cuentas (
    numero_cuenta    VARCHAR(20)    NOT NULL,
    tipo_cuenta      VARCHAR(20)    NOT NULL,
    saldo_inicial    DECIMAL(15, 2) NOT NULL DEFAULT 0,
    saldo_disponible DECIMAL(15, 2) NOT NULL DEFAULT 0,
    estado           BOOLEAN        NOT NULL DEFAULT TRUE,
    cliente_id       VARCHAR(50)    NOT NULL,
    version          BIGINT         NOT NULL DEFAULT 0,
    CONSTRAINT pk_cuentas PRIMARY KEY (numero_cuenta)
);

CREATE INDEX idx_cuentas_cliente_id ON cuentas (cliente_id);
