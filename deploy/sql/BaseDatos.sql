-- BaseDatos.sql - Esquema y datos de ejemplo del enunciado
-- Ejecutar en db_clientes (secciones 1-2) y db_cuentas (secciones 3-4)

-- ============================================================
-- SECCION 1: db_clientes - esquema
-- ============================================================
-- (Aplicable a db_clientes; Hibernate genera el esquema con ddl-auto=update,
--  este script lo documenta y siembra los datos del enunciado)

CREATE TABLE IF NOT EXISTS persona (
    persona_id      BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(120) NOT NULL,
    genero          VARCHAR(20)  NOT NULL,
    edad            INTEGER      NOT NULL,
    identificacion  VARCHAR(30)  NOT NULL,
    direccion       VARCHAR(200),
    telefono        VARCHAR(20),
    CONSTRAINT uk_persona_identificacion UNIQUE (identificacion)
);

CREATE TABLE IF NOT EXISTS cliente (
    cliente_id   BIGSERIAL PRIMARY KEY,
    contrasena   VARCHAR(60) NOT NULL,
    estado       BOOLEAN     NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_cliente_persona FOREIGN KEY (cliente_id)
        REFERENCES persona (persona_id)
);

-- ============================================================
-- SECCION 2: db_clientes - datos del caso de uso 1
-- ============================================================
INSERT INTO persona (nombre, genero, edad, identificacion, direccion, telefono)
VALUES
    ('Jose Lema', 'Masculino', 35, '1712345678', 'Otavalo sn y principal', '098254785'),
    ('Marianela Montalvo', 'Femenino', 32, '097548965', 'Amazonas y NNUU', '097548965'),
    ('Juan Osorio', 'Masculino', 28, '098874587', '13 junio y Equinoccial', '098874587')
ON CONFLICT (identificacion) DO NOTHING;

INSERT INTO cliente (cliente_id, contrasena, estado)
SELECT p.persona_id, v.contrasena, TRUE
FROM (VALUES
    ('1712345678', '1234'),
    ('097548965', '5678'),
    ('098874587', '1245')
) AS v(identificacion, contrasena)
JOIN persona p ON p.identificacion = v.identificacion
WHERE NOT EXISTS (SELECT 1 FROM cliente c WHERE c.cliente_id = p.persona_id);

-- ============================================================
-- SECCION 3: db_cuentas - esquema
-- ============================================================
CREATE TABLE IF NOT EXISTS cliente_proyeccion (
    cliente_id      BIGINT PRIMARY KEY,
    nombre          VARCHAR(120) NOT NULL,
    identificacion  VARCHAR(30),
    estado          BOOLEAN
);

CREATE TABLE IF NOT EXISTS cuenta (
    cuenta_id         BIGSERIAL PRIMARY KEY,
    numero_cuenta     VARCHAR(20)  NOT NULL,
    tipo_cuenta       VARCHAR(20)  NOT NULL,
    saldo_inicial     NUMERIC(14,2) NOT NULL,
    saldo_disponible  NUMERIC(14,2) NOT NULL,
    estado            BOOLEAN      NOT NULL,
    cliente_id        BIGINT       NOT NULL,
    CONSTRAINT uk_cuenta_numero UNIQUE (numero_cuenta)
);

CREATE TABLE IF NOT EXISTS movimiento (
    movimiento_id   BIGSERIAL PRIMARY KEY,
    fecha           TIMESTAMP     NOT NULL,
    tipo_movimiento VARCHAR(20)   NOT NULL,
    valor           NUMERIC(14,2) NOT NULL,
    saldo           NUMERIC(14,2) NOT NULL,
    cuenta_id       BIGINT        NOT NULL,
    CONSTRAINT fk_movimiento_cuenta FOREIGN KEY (cuenta_id)
        REFERENCES cuenta (cuenta_id)
);

-- ============================================================
-- SECCION 4: db_cuentas - datos de los casos de uso 2-4
-- ============================================================
INSERT INTO cliente_proyeccion (cliente_id, nombre, identificacion, estado)
VALUES
    (1, 'Jose Lema', '1712345678', TRUE),
    (2, 'Marianela Montalvo', '097548965', TRUE),
    (3, 'Juan Osorio', '098874587', TRUE)
ON CONFLICT (cliente_id) DO NOTHING;

INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_disponible, estado, cliente_id)
VALUES
    ('478758', 'Ahorro',    2000, 2000, TRUE, 1),
    ('225487', 'Corriente',  100,  100, TRUE, 2),
    ('495878', 'Ahorros',      0,    0, TRUE, 3),
    ('496825', 'Ahorros',    540,  540, TRUE, 2)
ON CONFLICT (numero_cuenta) DO NOTHING;

-- Movimientos del caso de uso 4 (fechas del caso de uso 5)
INSERT INTO movimiento (fecha, tipo_movimiento, valor, saldo, cuenta_id)
SELECT '2022-02-10 10:00:00', 'DEPOSITO', 600, 700, c.cuenta_id
FROM cuenta c WHERE c.numero_cuenta = '225487'
AND NOT EXISTS (SELECT 1 FROM movimiento m WHERE m.cuenta_id = c.cuenta_id);

INSERT INTO movimiento (fecha, tipo_movimiento, valor, saldo, cuenta_id)
SELECT '2022-02-08 10:00:00', 'RETIRO', -540, 0, c.cuenta_id
FROM cuenta c WHERE c.numero_cuenta = '496825'
AND NOT EXISTS (SELECT 1 FROM movimiento m WHERE m.cuenta_id = c.cuenta_id);
