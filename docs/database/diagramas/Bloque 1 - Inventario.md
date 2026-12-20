#### Bloque 1 - inventario

```mermaid
erDiagram
    ALMACEN ||--o{ UBICACION : tiene
    CATEGORIA ||--o{ PRODUCTO : agrupa
    PRODUCTO ||--o{ PRODUCTO_ALMACEN : "se configura en"
    ALMACEN ||--o{ PRODUCTO_ALMACEN : configura
    PRODUCTO ||--o{ MOVIMIENTO : aparece
    USUARIO ||--o{ MOVIMIENTO : registra
    UBICACION |o--o{ MOVIMIENTO : "origen"
    UBICACION |o--o{ MOVIMIENTO : "destino"

    ALMACEN {
        integer id_almacen PK
        text codigo UK
        text nombre
        text direccion
        integer activo
    }
    UBICACION {
        integer id_ubicacion PK
        integer id_almacen FK
        text codigo
        text descripcion
        integer activa
    }
    CATEGORIA {
        integer id_categoria PK
        text nombre UK
        text descripcion
    }
    PRODUCTO {
        integer id_producto PK
        integer id_categoria FK
        text codigo UK
        text codigo_barras UK
        text nombre
        integer activo
    }
    PRODUCTO_ALMACEN {
        integer id_producto PK, FK
        integer id_almacen PK, FK
        integer stock_minimo
        integer stock_maximo
    }
    USUARIO {
        integer id_usuario PK
        text nombre
        text correo UK
        text clave_hash
        text rol
        integer activo
    }
    MOVIMIENTO {
        integer id_movimiento PK
        integer id_producto FK
        integer id_usuario FK
        text tipo
        integer cantidad
        integer id_origen FK
        integer id_destino FK
        integer fecha
        text observaciones
    }
```
