-- StockScan SGA: ejecutar en una base nueva.
-- Requiere SQLite 3.37 o posterior (tablas STRICT).
-- Ojo: las claves foráneas hay que activarlas en CADA conexión
-- (PRAGMA foreign_keys = ON). Este script solo vale para la sesión actual.

PRAGMA foreign_keys = ON;
PRAGMA encoding = 'UTF-8';

BEGIN;

CREATE TABLE almacen (
    id_almacen INTEGER PRIMARY KEY,
    codigo TEXT NOT NULL UNIQUE
        CHECK(length(trim(codigo)) > 0),
    nombre TEXT NOT NULL
        CHECK(length(trim(nombre)) > 0),
    direccion TEXT,
    activo INTEGER NOT NULL DEFAULT 1
        CHECK(activo IN (0,1))
) STRICT;

CREATE TABLE ubicacion (
    id_ubicacion INTEGER PRIMARY KEY,
    id_almacen INTEGER NOT NULL
        REFERENCES almacen(id_almacen) ON DELETE RESTRICT,
    codigo TEXT NOT NULL
        CHECK(length(trim(codigo)) > 0),
    descripcion TEXT,
    activa INTEGER NOT NULL DEFAULT 1
        CHECK(activa IN (0,1)),
    UNIQUE(id_almacen,codigo),
    UNIQUE(id_ubicacion,id_almacen)
) STRICT;

CREATE TABLE categoria (
    id_categoria INTEGER PRIMARY KEY,
    nombre TEXT NOT NULL UNIQUE
        CHECK(length(trim(nombre)) > 0),
    descripcion TEXT
) STRICT;

CREATE TABLE producto (
    id_producto INTEGER PRIMARY KEY,
    id_categoria INTEGER NOT NULL
        REFERENCES categoria(id_categoria) ON DELETE RESTRICT,
    codigo TEXT NOT NULL UNIQUE
        CHECK(length(trim(codigo)) > 0),
    codigo_barras TEXT UNIQUE
        CHECK(
            codigo_barras IS NULL
            OR length(trim(codigo_barras)) > 0
        ),
    nombre TEXT NOT NULL
        CHECK(length(trim(nombre)) > 0),
    activo INTEGER NOT NULL DEFAULT 1
        CHECK(activo IN (0,1))
) STRICT;

CREATE TABLE producto_almacen (
    id_producto INTEGER NOT NULL
        REFERENCES producto(id_producto) ON DELETE RESTRICT,
    id_almacen INTEGER NOT NULL
        REFERENCES almacen(id_almacen) ON DELETE RESTRICT,
    stock_minimo INTEGER NOT NULL DEFAULT 0
        CHECK(stock_minimo >= 0),
    stock_maximo INTEGER NOT NULL
        CHECK(stock_maximo >= stock_minimo),
    PRIMARY KEY(id_producto,id_almacen)
) STRICT;

CREATE TABLE usuario (
    id_usuario INTEGER PRIMARY KEY,
    nombre TEXT NOT NULL
        CHECK(length(trim(nombre)) > 0),
    correo TEXT NOT NULL COLLATE NOCASE UNIQUE
        CHECK(length(trim(correo)) > 0),
    clave_hash TEXT
        CHECK(
            clave_hash IS NULL
            OR length(trim(clave_hash)) > 0
        ),
    rol TEXT NOT NULL
        CHECK(rol IN ('OPERARIO','SUPERVISOR','ADMIN')),
    activo INTEGER NOT NULL DEFAULT 1
        CHECK(activo IN (0,1))
) STRICT;

CREATE TABLE movimiento (
    id_movimiento INTEGER PRIMARY KEY,
    id_producto INTEGER NOT NULL
        REFERENCES producto(id_producto) ON DELETE RESTRICT,
    id_usuario INTEGER NOT NULL
        REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
    tipo TEXT NOT NULL
        CHECK(tipo IN ('ENTRADA','SALIDA','TRASPASO')),
    cantidad INTEGER NOT NULL
        CHECK(cantidad BETWEEN 1 AND 1000000),
    id_origen INTEGER
        REFERENCES ubicacion(id_ubicacion) ON DELETE RESTRICT,
    id_destino INTEGER
        REFERENCES ubicacion(id_ubicacion) ON DELETE RESTRICT,
    fecha INTEGER NOT NULL
        DEFAULT (CAST(strftime('%s','now') AS INTEGER))
        CHECK(fecha >= 0),
    observaciones TEXT,
    CHECK(
        (
            tipo='ENTRADA'
            AND id_origen IS NULL
            AND id_destino IS NOT NULL
        )
        OR
        (
            tipo='SALIDA'
            AND id_origen IS NOT NULL
            AND id_destino IS NULL
        )
        OR
        (
            tipo='TRASPASO'
            AND id_origen IS NOT NULL
            AND id_destino IS NOT NULL
            AND id_origen<>id_destino
        )
    )
) STRICT;

CREATE TABLE turno (
    id_turno INTEGER PRIMARY KEY,
    id_usuario INTEGER NOT NULL
        REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
    id_almacen INTEGER NOT NULL
        REFERENCES almacen(id_almacen) ON DELETE RESTRICT,
    inicio INTEGER NOT NULL CHECK(inicio >= 0),
    fin INTEGER NOT NULL CHECK(fin > inicio)
) STRICT;

CREATE TABLE tarea (
    id_tarea INTEGER PRIMARY KEY,
    id_usuario INTEGER NOT NULL
        REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
    id_almacen INTEGER NOT NULL
        REFERENCES almacen(id_almacen) ON DELETE RESTRICT,
    id_ubicacion INTEGER,
    id_producto INTEGER,
    titulo TEXT NOT NULL
        CHECK(length(trim(titulo)) > 0),
    descripcion TEXT,
    prevista INTEGER NOT NULL CHECK(prevista >= 0),
    estado TEXT NOT NULL DEFAULT 'PENDIENTE'
        CHECK(
            estado IN (
                'PENDIENTE',
                'EN_CURSO',
                'COMPLETADA'
            )
        ),
    FOREIGN KEY(id_ubicacion,id_almacen)
        REFERENCES ubicacion(id_ubicacion,id_almacen)
        ON DELETE RESTRICT,
    FOREIGN KEY(id_producto,id_almacen)
        REFERENCES producto_almacen(id_producto,id_almacen)
        ON DELETE RESTRICT
) STRICT;

CREATE TABLE fichaje (
    id_fichaje INTEGER PRIMARY KEY,
    id_usuario INTEGER NOT NULL
        REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
    id_almacen INTEGER NOT NULL
        REFERENCES almacen(id_almacen) ON DELETE RESTRICT,
    entrada INTEGER NOT NULL CHECK(entrada >= 0),
    salida INTEGER
        CHECK(salida IS NULL OR salida > entrada)
) STRICT;

CREATE TABLE mensaje (
    id_mensaje INTEGER PRIMARY KEY,
    id_usuario INTEGER NOT NULL
        REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
    contenido TEXT NOT NULL
        CHECK(length(trim(contenido)) BETWEEN 1 AND 2000),
    fecha INTEGER NOT NULL
        DEFAULT (CAST(strftime('%s','now') AS INTEGER))
        CHECK(fecha >= 0)
) STRICT;

-- Índices para las relaciones y consultas habituales.

CREATE INDEX idx_producto_categoria
    ON producto(id_categoria);

CREATE INDEX idx_pa_almacen
    ON producto_almacen(id_almacen);

CREATE INDEX idx_mov_producto_fecha
    ON movimiento(id_producto,fecha);

CREATE INDEX idx_mov_usuario
    ON movimiento(id_usuario);

CREATE INDEX idx_mov_origen
    ON movimiento(id_origen);

CREATE INDEX idx_mov_destino
    ON movimiento(id_destino);

CREATE INDEX idx_turno_usuario
    ON turno(id_usuario,inicio);

CREATE INDEX idx_turno_almacen
    ON turno(id_almacen);

CREATE INDEX idx_tarea_usuario
    ON tarea(id_usuario,prevista);

CREATE INDEX idx_tarea_almacen
    ON tarea(id_almacen);

CREATE INDEX idx_tarea_ubicacion
    ON tarea(id_ubicacion,id_almacen);

CREATE INDEX idx_tarea_producto
    ON tarea(id_producto,id_almacen);

CREATE INDEX idx_fichaje_usuario
    ON fichaje(id_usuario,entrada);

CREATE INDEX idx_fichaje_almacen
    ON fichaje(id_almacen);

CREATE UNIQUE INDEX un_fichaje_abierto
    ON fichaje(id_usuario)
    WHERE salida IS NULL;

CREATE INDEX idx_mensaje_usuario
    ON mensaje(id_usuario,fecha);

-- Cada movimiento suma en destino y resta en origen.

CREATE VIEW existencias AS
SELECT
    id_producto,
    id_ubicacion,
    SUM(unidades) AS cantidad
FROM (
    SELECT
        id_producto,
        id_destino AS id_ubicacion,
        cantidad AS unidades
    FROM movimiento
    WHERE id_destino IS NOT NULL

    UNION ALL

    SELECT
        id_producto,
        id_origen AS id_ubicacion,
        -cantidad AS unidades
    FROM movimiento
    WHERE id_origen IS NOT NULL
)
GROUP BY id_producto,id_ubicacion;

-- Incluye los productos configurados aunque tengan saldo cero.

CREATE VIEW stock_almacen AS
SELECT
    pa.id_producto,
    pa.id_almacen,
    COALESCE(SUM(e.cantidad),0) AS cantidad
FROM producto_almacen pa
LEFT JOIN ubicacion u
    ON u.id_almacen=pa.id_almacen
LEFT JOIN existencias e
    ON e.id_ubicacion=u.id_ubicacion
    AND e.id_producto=pa.id_producto
GROUP BY pa.id_producto,pa.id_almacen;

CREATE VIEW alertas_stock AS
SELECT
    s.id_producto,
    s.id_almacen,
    s.cantidad,
    pa.stock_minimo,
    CASE
        WHEN s.cantidad=0 THEN 'AGOTADO'
        ELSE 'BAJO'
    END AS estado
FROM stock_almacen s
JOIN producto_almacen pa
    USING(id_producto,id_almacen)
JOIN producto p
    USING(id_producto)
JOIN almacen a
    USING(id_almacen)
WHERE p.activo=1
    AND a.activo=1
    AND (
        s.cantidad=0
        OR s.cantidad<pa.stock_minimo
    );

-- Comprobaciones antes de registrar un movimiento.
-- CAMBIO respecto a la primera versión: se permite sacar stock de una
-- ubicación o almacén inactivos (SALIDA o TRASPASO) para poder vaciarlos.
-- El destino sí tiene que estar activo. Un producto inactivo solo admite
-- SALIDA.

CREATE TRIGGER validar_movimiento
BEFORE INSERT ON movimiento
BEGIN
    SELECT CASE
        WHEN EXISTS(
            SELECT 1
            FROM movimiento
            WHERE id_movimiento=NEW.id_movimiento
        )
        THEN RAISE(
            ABORT,
            'No se puede reemplazar un movimiento'
        )
    END;

    SELECT CASE
        WHEN EXISTS(
            SELECT 1 FROM usuario
            WHERE id_usuario=NEW.id_usuario
                AND activo=0
        )
        THEN RAISE(ABORT, 'Usuario inactivo')
    END;

    SELECT CASE
        WHEN NEW.tipo<>'SALIDA'
        AND EXISTS(
            SELECT 1 FROM producto
            WHERE id_producto=NEW.id_producto
                AND activo=0
        )
        THEN RAISE(
            ABORT,
            'Producto inactivo: solo se permite sacar stock'
        )
    END;

    SELECT CASE
        WHEN NEW.id_destino IS NOT NULL
        AND EXISTS(
            SELECT 1
            FROM ubicacion u
            JOIN almacen a USING(id_almacen)
            WHERE u.id_ubicacion=NEW.id_destino
                AND (u.activa=0 OR a.activo=0)
        )
        THEN RAISE(
            ABORT,
            'Ubicacion o almacen de destino inactivos'
        )
    END;

    SELECT CASE
        WHEN EXISTS(
            SELECT 1
            FROM ubicacion u
            WHERE u.id_ubicacion IN (
                NEW.id_origen,
                NEW.id_destino
            )
            AND NOT EXISTS(
                SELECT 1
                FROM producto_almacen pa
                WHERE pa.id_producto=NEW.id_producto
                    AND pa.id_almacen=u.id_almacen
            )
        )
        THEN RAISE(
            ABORT,
            'Producto sin configurar en el almacen'
        )
    END;

    SELECT CASE
        WHEN NEW.id_origen IS NOT NULL
        AND NEW.cantidad > COALESCE(
            (
                SELECT cantidad
                FROM existencias
                WHERE id_producto=NEW.id_producto
                    AND id_ubicacion=NEW.id_origen
            ),
            0
        )
        THEN RAISE(
            ABORT,
            'Existencias insuficientes'
        )
    END;

    SELECT CASE
        WHEN NEW.id_destino IS NOT NULL
        AND EXISTS(
            SELECT 1
            FROM ubicacion d
            JOIN producto_almacen pa
                ON pa.id_almacen=d.id_almacen
            JOIN stock_almacen s
                ON s.id_almacen=pa.id_almacen
                AND s.id_producto=pa.id_producto
            WHERE d.id_ubicacion=NEW.id_destino
                AND pa.id_producto=NEW.id_producto
                AND (
                    NEW.id_origen IS NULL
                    OR d.id_almacen<>(
                        SELECT id_almacen
                        FROM ubicacion
                        WHERE id_ubicacion=NEW.id_origen
                    )
                )
                AND s.cantidad+NEW.cantidad>pa.stock_maximo
        )
        THEN RAISE(
            ABORT,
            'Se supera el maximo del almacen de destino'
        )
    END;
END;

CREATE TRIGGER no_editar_movimiento
BEFORE UPDATE ON movimiento
BEGIN
    SELECT RAISE(
        ABORT,
        'Registrar una correccion mediante otro movimiento'
    );
END;

CREATE TRIGGER no_borrar_movimiento
BEFORE DELETE ON movimiento
BEGIN
    SELECT RAISE(
        ABORT,
        'El historial de movimientos no se borra'
    );
END;

-- Evita que el historial pase a otro almacén al editar una ubicación.

CREATE TRIGGER no_cambiar_almacen
BEFORE UPDATE OF id_almacen ON ubicacion
WHEN NEW.id_almacen<>OLD.id_almacen
AND EXISTS(
    SELECT 1
    FROM movimiento
    WHERE id_origen=OLD.id_ubicacion
        OR id_destino=OLD.id_ubicacion
)
BEGIN
    SELECT RAISE(
        ABORT,
        'La ubicacion tiene historial'
    );
END;

CREATE TRIGGER validar_maximo
BEFORE UPDATE OF stock_maximo ON producto_almacen
WHEN NEW.stock_maximo<(
    SELECT cantidad
    FROM stock_almacen
    WHERE id_producto=OLD.id_producto
        AND id_almacen=OLD.id_almacen
)
BEGIN
    SELECT RAISE(
        ABORT,
        'El maximo es inferior al stock actual'
    );
END;

CREATE TRIGGER no_cambiar_configuracion
BEFORE UPDATE OF id_producto,id_almacen ON producto_almacen
WHEN NEW.id_producto<>OLD.id_producto
    OR NEW.id_almacen<>OLD.id_almacen
BEGIN
    SELECT RAISE(
        ABORT,
        'Crear otra configuracion sin cambiar sus claves'
    );
END;

CREATE TRIGGER no_borrar_configuracion
BEFORE DELETE ON producto_almacen
WHEN EXISTS(
    SELECT 1
    FROM movimiento m
    JOIN ubicacion u
        ON u.id_ubicacion=m.id_origen
        OR u.id_ubicacion=m.id_destino
    WHERE m.id_producto=OLD.id_producto
        AND u.id_almacen=OLD.id_almacen
)
BEGIN
    SELECT RAISE(
        ABORT,
        'La configuracion tiene historial'
    );
END;

-- Para cambiar los límites se utiliza UPDATE, no REPLACE.

CREATE TRIGGER no_reemplazar_configuracion
BEFORE INSERT ON producto_almacen
WHEN EXISTS(
    SELECT 1
    FROM producto_almacen
    WHERE id_producto=NEW.id_producto
        AND id_almacen=NEW.id_almacen
)
BEGIN
    SELECT RAISE(
        ABORT,
        'Usar UPDATE para modificar los limites'
    );
END;

PRAGMA user_version=1;

COMMIT;
