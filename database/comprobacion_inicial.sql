SELECT sqlite_version();

PRAGMA foreign_keys;

SELECT name
FROM sqlite_master
WHERE type='table'
ORDER BY name;

SELECT name
FROM sqlite_master
WHERE type='view'
ORDER BY name;

SELECT *
FROM stock_almacen
ORDER BY id_almacen;
