INSERT INTO movimiento
    (id_producto,id_usuario,tipo,cantidad,id_origen,id_destino)
VALUES
    (1,1,'TRASPASO',10,1,2);

SELECT * FROM existencias ORDER BY id_ubicacion;