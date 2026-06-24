CREATE TABLE personas (
    identificacion VARCHAR(20)  NOT NULL,
    nombre         VARCHAR(100) NOT NULL,
    genero         VARCHAR(20),
    edad           INTEGER,
    direccion      VARCHAR(200),
    telefono       VARCHAR(20),
    CONSTRAINT pk_personas PRIMARY KEY (identificacion)
);
