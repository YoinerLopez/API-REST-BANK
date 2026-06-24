CREATE TABLE movimientos (
    movimiento_id   BIGSERIAL      NOT NULL,
    fecha           DATE           NOT NULL,
    tipo_movimiento VARCHAR(20)    NOT NULL,
    valor           DECIMAL(15, 2) NOT NULL,
    saldo           DECIMAL(15, 2) NOT NULL,
    numero_cuenta   VARCHAR(20)    NOT NULL,
    CONSTRAINT pk_movimientos         PRIMARY KEY (movimiento_id),
    CONSTRAINT fk_movimientos_cuentas FOREIGN KEY (numero_cuenta)
        REFERENCES cuentas (numero_cuenta)
        ON DELETE CASCADE
);

CREATE INDEX idx_movimientos_numero_cuenta ON movimientos (numero_cuenta);
CREATE INDEX idx_movimientos_fecha         ON movimientos (fecha);
