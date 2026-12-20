#### Bloque 2 - equipo y comunicación

```mermaid
erDiagram
    USUARIO ||--o{ TURNO : tiene
    ALMACEN ||--o{ TURNO : "se trabaja en"
    USUARIO ||--o{ TAREA : "es responsable de"
    ALMACEN ||--o{ TAREA : pertenece
    UBICACION |o--o{ TAREA : "se refiere a"
    PRODUCTO_ALMACEN |o--o{ TAREA : "se refiere a"
    USUARIO ||--o{ FICHAJE : realiza
    ALMACEN ||--o{ FICHAJE : "se registra en"
    USUARIO ||--o{ MENSAJE : escribe

    USUARIO {
        integer id_usuario PK
        text nombre
        text correo UK
        text rol
    }
    ALMACEN {
        integer id_almacen PK
        text nombre
    }
    TURNO {
        integer id_turno PK
        integer id_usuario FK
        integer id_almacen FK
        integer inicio
        integer fin
    }
    TAREA {
        integer id_tarea PK
        integer id_usuario FK
        integer id_almacen FK
        integer id_ubicacion FK
        integer id_producto FK
        text titulo
        text descripcion
        text estado
        integer prevista
    }
    FICHAJE {
        integer id_fichaje PK
        integer id_usuario FK
        integer id_almacen FK
        integer entrada
        integer salida
    }
    MENSAJE {
        integer id_mensaje PK
        integer id_usuario FK
        text contenido
        integer fecha
    }
    UBICACION {
        integer id_ubicacion PK
        text codigo
    }
    PRODUCTO_ALMACEN {
        integer id_producto PK, FK
        integer id_almacen PK, FK
        integer stock_minimo
        integer stock_maximo
    }
```

### Aclaraciones sobre las tareas

- `descripcion` es de tipo `TEXT` y admite valores nulos.
- La referencia a `UBICACION` utiliza conjuntamente
  `id_ubicacion` e `id_almacen`.
- La referencia a `PRODUCTO_ALMACEN` utiliza conjuntamente
  `id_producto` e `id_almacen`.
- Una tarea puede no tener ubicación ni producto asociados.
- Si se informa una ubicación, debe pertenecer al almacén de la tarea.
- Si se informa un producto, debe estar configurado en ese almacén.
- Las entidades compartidas se muestran resumidas; su definición
  completa aparece en el bloque de inventario.
- El diagrama refleja el esquema actual. Las decisiones pendientes
  sobre roles, chat y fichajes se resolverán en los requisitos.
