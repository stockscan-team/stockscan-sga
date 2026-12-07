-- Datos ficticios de demostración. Ejecutar una sola vez sobre una base recién creada.
PRAGMA foreign_keys = ON;

BEGIN;

INSERT INTO almacen (id_almacen,codigo,nombre) VALUES
    (1,'ALM-01','Principal'),
    (2,'ALM-02','Secundario');

INSERT INTO ubicacion (id_ubicacion,id_almacen,codigo) VALUES
    (1,1,'EST-01'),
    (2,1,'EST-02'),
    (3,2,'EST-01');

INSERT INTO categoria (id_categoria,nombre) VALUES
    (1,'Ferretería');

INSERT INTO producto (id_producto,id_categoria,codigo,codigo_barras,nombre) VALUES
    (1,1,'P-01','0001','Tornillo M8');

INSERT INTO producto_almacen (id_producto,id_almacen,stock_minimo,stock_maximo) VALUES
    (1,1,20,200),
    (1,2,10,50);

-- Usuario sin credencial: no puede iniciar sesión.
INSERT INTO usuario (id_usuario,nombre,correo,rol) VALUES
    (1,'Operario de ejemplo','prueba@example.invalid','OPERARIO');

COMMIT;

