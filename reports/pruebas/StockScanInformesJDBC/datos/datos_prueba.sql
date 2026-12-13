-- Datos ficticios para comparar el informe JDBC con el informe CSV.
-- Ejecutar únicamente sobre una base de pruebas recién creada.

PRAGMA foreign_keys = ON;

BEGIN TRANSACTION;

INSERT INTO almacen (id_almacen, codigo, nombre)
VALUES
    (1, 'ALM-01', 'Principal'),
    (2, 'ALM-02', 'Secundario');

INSERT INTO ubicacion (id_ubicacion, id_almacen, codigo, descripcion)
VALUES
    (1, 1, 'A-01', 'Estantería de pruebas del almacén principal'),
    (2, 2, 'B-01', 'Estantería de pruebas del almacén secundario');

INSERT INTO categoria (id_categoria, nombre)
VALUES (1, 'Material de pruebas');

INSERT INTO producto (id_producto, id_categoria, codigo, nombre)
VALUES
    (1, 1, 'PR-001', 'Tornillos M6'),
    (2, 1, 'PR-002', 'Guantes de trabajo'),
    (3, 1, 'PR-003', 'Cajas de embalaje'),
    (4, 1, 'PR-004', 'Cinta adhesiva');

-- Configuramos las cinco combinaciones de producto y almacén del CSV.
INSERT INTO producto_almacen
    (id_producto, id_almacen, stock_minimo, stock_maximo)
VALUES
    (1, 1, 0, 1000),
    (2, 1, 0, 1000),
    (3, 1, 0, 1000),
    (1, 2, 0, 1000),
    (4, 2, 0, 1000);

-- Usuario ficticio sin contraseña configurada.
-- Solo identifica al responsable de los movimientos de esta prueba.
INSERT INTO usuario
    (id_usuario, nombre, correo, clave_hash, rol, activo)
VALUES
    (1, 'Operario de pruebas', 'operario@example.invalid',
     NULL, 'OPERARIO', 1);

-- Las entradas generan las existencias utilizadas en el informe.
INSERT INTO movimiento
    (id_producto, id_usuario, tipo, cantidad,
     id_destino, fecha, observaciones)
VALUES
    (1, 1, 'ENTRADA', 120, 1, 1797033600, 'Datos ficticios para informes'),
    (2, 1, 'ENTRADA', 35, 1, 1797033600, 'Datos ficticios para informes'),
    (1, 1, 'ENTRADA', 40, 2, 1797033600, 'Datos ficticios para informes'),
    (4, 1, 'ENTRADA', 18, 2, 1797033600, 'Datos ficticios para informes');

-- Cajas de embalaje no tiene movimientos: debe aparecer con stock cero.

COMMIT;
