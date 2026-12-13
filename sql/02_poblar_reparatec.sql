-- =====================================================================
--  ReparaTec — 2) Datos de prueba (ficticios)
--
--  Docker lo ejecuta solo, después de 01, la primera vez que arranca.
--  Si quieres partir con las tablas vacías, borra este archivo antes del primer  docker compose up -d
--
--  Costos esperados en la aplicación:
--    Camila tiene 3 equipos -> cada uno con 10% de descuento (variante R4)
--      OT-00001 Celular  128 GB, trizado, con respaldo : 25.000 + 30.000 + 8.000 = 63.000 -> 56.700
--      OT-00002 Notebook macOS, sin respaldo           : 40.000 + 10.000         = 50.000 -> 45.000
--      OT-00003 Consola  PlayStation, 2 controles       : 30.000 + 2 x 5.000      = 40.000 -> 36.000
--    Diego tiene 2 equipos -> sin descuento
--      OT-00004 Notebook Windows, con respaldo          : 40.000 + 8.000          = 48.000
--      OT-00005 Consola  Nintendo, 0 controles          : 30.000
--    Valentina tiene 1 equipo -> sin descuento
--      OT-00006 Celular  64 GB, sin daño ni respaldo    : 25.000
-- =====================================================================

SET NAMES utf8mb4;
USE reparatec;

-- Dueños: rut, nombre completo, teléfono
INSERT INTO dueno (rut, nombre_completo, telefono) VALUES
    ('12345678-9', 'Camila Rojas Fuentes',  '912345678'),
    ('9876543-2',  'Diego Muñoz Soto',       '987654321'),
    ('15678234-K', 'Valentina Pérez Lagos',  '956781234');

-- Celulares: orden, marca, modelo, año, estado, dueño, almacenamiento, ¿trizado?, ¿respaldo?
INSERT INTO celular (numero_orden, marca, modelo, anio_fabricacion, estado, rut_dueno,
                     almacenamiento_gb, pantalla_trizada, respaldo_solicitado) VALUES
    ('OT-00001', 'Samsung', 'Galaxy A54',     2023, 'En reparación', '12345678-9', 128, TRUE,  TRUE),
    ('OT-00006', 'Xiaomi',  'Redmi Note 12',  2023, 'Recibido',      '15678234-K',  64, FALSE, FALSE);

-- Notebooks: orden, marca, modelo, año, estado, dueño, RAM, sistema operativo, ¿respaldo?
INSERT INTO notebook (numero_orden, marca, modelo, anio_fabricacion, estado, rut_dueno,
                      ram_gb, sistema_operativo, respaldo_solicitado) VALUES
    ('OT-00002', 'Apple',  'MacBook Air M2', 2022, 'En diagnóstico', '12345678-9',  8, 'macOS',   FALSE),
    ('OT-00004', 'Lenovo', 'ThinkPad E14',   2020, 'Listo',          '9876543-2',  16, 'Windows', TRUE);

-- Consolas: orden, marca, modelo, año, estado, dueño, plataforma, controles
INSERT INTO consola (numero_orden, marca, modelo, anio_fabricacion, estado, rut_dueno,
                     plataforma, numero_controles) VALUES
    ('OT-00003', 'Sony',     'PlayStation 5', 2021, 'Recibido',  '12345678-9', 'PlayStation', 2),
    ('OT-00005', 'Nintendo', 'Switch OLED',   2022, 'Entregado', '9876543-2',  'Nintendo',    0);

-- Verificación (cada tabla por separado)
SELECT * FROM dueno;
SELECT * FROM celular;
SELECT * FROM notebook;
SELECT * FROM consola;
