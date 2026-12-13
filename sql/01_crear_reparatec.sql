-- =====================================================================
--  ReparaTec — 1) Tablas, claves y permisos (versión Docker)
--
--  Docker ejecuta este archivo SOLO la primera vez que arranca el contenedor
--  (cuando el volumen está vacío). Antes de ejecutarlo, Docker ya creó:
--    - la base de datos "reparatec"            (MYSQL_DATABASE en docker-compose.yml)
--    - el usuario "reparatec_app" con su clave  (MYSQL_USER / MYSQL_PASSWORD en docker-compose.yml)
--  Por eso aquí NO va ninguna contraseña.
--
--  Diseño (3FN):
--    - dueno: una fila por dueño, identificado por su RUT.
--    - celular, notebook, consola: una tabla por tipo de equipo. Cada una guarda los datos
--      comunes (de Equipo) y sus datos propios. Se identifican por el número de orden.
--    - Cada equipo apunta a su dueño con una clave foránea (rut_dueno -> dueno.rut):
--      un dueño puede tener muchos equipos y cada equipo tiene un solo dueño (1 a N).
-- =====================================================================

SET NAMES utf8mb4;   -- para que las tildes y la ñ se guarden bien
USE reparatec;

-- =============================================
-- TABLA DUENO (entidad relacionada)
-- =============================================
CREATE TABLE IF NOT EXISTS dueno (
    rut              VARCHAR(10)  NOT NULL,
    nombre_completo  VARCHAR(100) NOT NULL,
    telefono         CHAR(9)      NOT NULL,

    PRIMARY KEY (rut),

    -- Las mismas reglas del modelo, también protegidas en la base
    CONSTRAINT chk_dueno_rut      CHECK (rut REGEXP '^[0-9]{7,8}-[0-9K]$'),
    CONSTRAINT chk_dueno_nombre   CHECK (CHAR_LENGTH(TRIM(nombre_completo)) > 0),
    CONSTRAINT chk_dueno_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE = InnoDB;

-- =============================================
-- TABLA CELULAR
-- =============================================
CREATE TABLE IF NOT EXISTS celular (
    numero_orden         CHAR(8)      NOT NULL,
    marca                VARCHAR(60)  NOT NULL,
    modelo               VARCHAR(60)  NOT NULL,
    anio_fabricacion     INT          NOT NULL,
    estado               VARCHAR(20)  NOT NULL DEFAULT 'Recibido',
    rut_dueno            VARCHAR(10)  NOT NULL,
    almacenamiento_gb    INT          NOT NULL,
    pantalla_trizada     BOOLEAN      NOT NULL DEFAULT FALSE,
    respaldo_solicitado  BOOLEAN      NOT NULL DEFAULT FALSE,

    PRIMARY KEY (numero_orden),
    CONSTRAINT fk_celular_dueno FOREIGN KEY (rut_dueno) REFERENCES dueno (rut),

    CONSTRAINT chk_celular_orden  CHECK (numero_orden REGEXP '^OT-[0-9]{5}$'),
    CONSTRAINT chk_celular_marca  CHECK (CHAR_LENGTH(TRIM(marca)) > 0),
    CONSTRAINT chk_celular_modelo CHECK (CHAR_LENGTH(TRIM(modelo)) > 0),
    CONSTRAINT chk_celular_anio   CHECK (anio_fabricacion BETWEEN 2000 AND 2026),
    CONSTRAINT chk_celular_estado CHECK (estado IN ('Recibido', 'En diagnóstico', 'En reparación', 'Listo', 'Entregado')),
    CONSTRAINT chk_celular_almac  CHECK (almacenamiento_gb IN (32, 64, 128, 256, 512, 1024))
) ENGINE = InnoDB;

-- =============================================
-- TABLA NOTEBOOK
-- =============================================
CREATE TABLE IF NOT EXISTS notebook (
    numero_orden         CHAR(8)      NOT NULL,
    marca                VARCHAR(60)  NOT NULL,
    modelo               VARCHAR(60)  NOT NULL,
    anio_fabricacion     INT          NOT NULL,
    estado               VARCHAR(20)  NOT NULL DEFAULT 'Recibido',
    rut_dueno            VARCHAR(10)  NOT NULL,
    ram_gb               INT          NOT NULL,
    sistema_operativo    VARCHAR(10)  NOT NULL,
    respaldo_solicitado  BOOLEAN      NOT NULL DEFAULT FALSE,

    PRIMARY KEY (numero_orden),
    CONSTRAINT fk_notebook_dueno FOREIGN KEY (rut_dueno) REFERENCES dueno (rut),

    CONSTRAINT chk_notebook_orden  CHECK (numero_orden REGEXP '^OT-[0-9]{5}$'),
    CONSTRAINT chk_notebook_marca  CHECK (CHAR_LENGTH(TRIM(marca)) > 0),
    CONSTRAINT chk_notebook_modelo CHECK (CHAR_LENGTH(TRIM(modelo)) > 0),
    CONSTRAINT chk_notebook_anio   CHECK (anio_fabricacion BETWEEN 2000 AND 2026),
    CONSTRAINT chk_notebook_estado CHECK (estado IN ('Recibido', 'En diagnóstico', 'En reparación', 'Listo', 'Entregado')),
    CONSTRAINT chk_notebook_ram    CHECK (ram_gb IN (4, 8, 16, 32, 64)),
    CONSTRAINT chk_notebook_so     CHECK (sistema_operativo IN ('Windows', 'Linux', 'macOS'))
) ENGINE = InnoDB;

-- =============================================
-- TABLA CONSOLA
-- =============================================
CREATE TABLE IF NOT EXISTS consola (
    numero_orden      CHAR(8)      NOT NULL,
    marca             VARCHAR(60)  NOT NULL,
    modelo            VARCHAR(60)  NOT NULL,
    anio_fabricacion  INT          NOT NULL,
    estado            VARCHAR(20)  NOT NULL DEFAULT 'Recibido',
    rut_dueno         VARCHAR(10)  NOT NULL,
    plataforma        VARCHAR(15)  NOT NULL,
    numero_controles  INT          NOT NULL DEFAULT 0,

    PRIMARY KEY (numero_orden),
    CONSTRAINT fk_consola_dueno FOREIGN KEY (rut_dueno) REFERENCES dueno (rut),

    CONSTRAINT chk_consola_orden      CHECK (numero_orden REGEXP '^OT-[0-9]{5}$'),
    CONSTRAINT chk_consola_marca      CHECK (CHAR_LENGTH(TRIM(marca)) > 0),
    CONSTRAINT chk_consola_modelo     CHECK (CHAR_LENGTH(TRIM(modelo)) > 0),
    CONSTRAINT chk_consola_anio       CHECK (anio_fabricacion BETWEEN 2000 AND 2026),
    CONSTRAINT chk_consola_estado     CHECK (estado IN ('Recibido', 'En diagnóstico', 'En reparación', 'Listo', 'Entregado')),
    CONSTRAINT chk_consola_plataforma CHECK (plataforma IN ('Xbox', 'PlayStation', 'Nintendo')),
    CONSTRAINT chk_consola_controles  CHECK (numero_controles BETWEEN 0 AND 4)
) ENGINE = InnoDB;

-- Docker le da al usuario de la app TODOS los permisos sobre "reparatec"
-- (incluso DROP TABLE). Se los recortamos a lo que la app realmente usa.
REVOKE ALL PRIVILEGES ON reparatec.* FROM 'reparatec_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON reparatec.* TO 'reparatec_app'@'%';
