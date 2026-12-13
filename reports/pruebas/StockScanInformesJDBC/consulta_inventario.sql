-- Una fila por producto y almacén, incluyendo existencias cero.
SELECT
    p.codigo AS codigo,
    p.nombre AS producto,
    a.nombre AS almacen,
    s.cantidad AS existencias
FROM stock_almacen s
JOIN producto p ON p.id_producto = s.id_producto
JOIN almacen a ON a.id_almacen = s.id_almacen
ORDER BY a.nombre, p.codigo;
