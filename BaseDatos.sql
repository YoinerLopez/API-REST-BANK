-- ============================================================
-- Banking Platform — Schema Script
-- Run against clientes_db and cuentas_db respectively
-- ============================================================

-- ──────────────────────────────────────────────────────────
-- DATABASE: clientes_db
-- ──────────────────────────────────────────────────────────

CREATE TABLE personas (
    identificacion VARCHAR(20)  NOT NULL,
    nombre         VARCHAR(100) NOT NULL,
    genero         VARCHAR(20),
    edad           INTEGER,
    direccion      VARCHAR(200),
    telefono       VARCHAR(20),
    CONSTRAINT pk_personas PRIMARY KEY (identificacion)
);

CREATE TABLE clientes (
    identificacion VARCHAR(20)  NOT NULL,
    cliente_id     VARCHAR(50)  NOT NULL,
    contrasena     VARCHAR(255) NOT NULL,
    estado         BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_clientes          PRIMARY KEY (identificacion),
    CONSTRAINT fk_clientes_personas FOREIGN KEY (identificacion)
        REFERENCES personas (identificacion) ON DELETE CASCADE,
    CONSTRAINT uq_clientes_cliente_id UNIQUE (cliente_id)
);

-- ──────────────────────────────────────────────────────────
-- DATABASE: cuentas_db
-- ──────────────────────────────────────────────────────────

CREATE TABLE clientes_reference (
    cliente_id VARCHAR(50)  NOT NULL,
    nombre     VARCHAR(100) NOT NULL,
    estado     BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_clientes_reference PRIMARY KEY (cliente_id)
);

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

CREATE TABLE movimientos (
    movimiento_id   BIGSERIAL      NOT NULL,
    fecha           DATE           NOT NULL,
    tipo_movimiento VARCHAR(20)    NOT NULL,
    valor           DECIMAL(15, 2) NOT NULL,
    saldo           DECIMAL(15, 2) NOT NULL,
    numero_cuenta   VARCHAR(20)    NOT NULL,
    CONSTRAINT pk_movimientos         PRIMARY KEY (movimiento_id),
    CONSTRAINT fk_movimientos_cuentas FOREIGN KEY (numero_cuenta)
        REFERENCES cuentas (numero_cuenta) ON DELETE CASCADE
);

CREATE INDEX idx_movimientos_numero_cuenta ON movimientos (numero_cuenta);
CREATE INDEX idx_movimientos_fecha         ON movimientos (fecha);
