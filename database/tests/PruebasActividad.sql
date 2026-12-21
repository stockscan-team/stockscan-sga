-- 1. Desactivar la ubicación 2 (contiene 10 unidades).
UPDATE ubicacion SET activa=0 WHERE id_ubicacion=2;

-- 2. Vaciarla hacia la ubicación 1: debe aceptarse.
INSERT INTO movimiento
    (id_producto,id_usuario,tipo,cantidad,id_origen,id_destino)
VALUES
    (1,1,'TRASPASO',10,2,1);

-- 3. Entrar unidades en ella: debe rechazarse.
INSERT INTO movimiento
    (id_producto,id_usuario,tipo,cantidad,id_destino)
VALUES
    (1,1,'ENTRADA',1,2);