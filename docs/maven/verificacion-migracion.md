# Verificación de la migración de Ant a Maven

Responsables: Carmen Monge.

## Resultado

La migración queda validada. No se han encontrado fallos provocados por el cambio a Maven.

| Comprobación | Resultado |
|---|---|
| `mvn clean install` desde la raíz | BUILD SUCCESS |
| Pruebas JUnit | 31, con 0 fallos, 0 errores y 0 omitidas |
| Ejecución desde NetBeans | Correcta |
| Ejecución del JAR en otro equipo | Correcta |

## Pantallas

| ID | Pantalla | Qué se ve | Resultado |
|---|---|---|---|
| PAN-01 | `Login` | Acceso, con el logotipo y los dos campos | Correcto |
| PAN-02 | `DashboardPanel` | Panel de control, con los cuatro indicadores | Correcto |
| PAN-03 | `StockPanel` | Stock, con la tabla de productos | Correcto |
| PAN-04 | `MapaAlmacenPanel` | Mapa del almacén, con las estanterías en colores | Correcto |
| PAN-05 | `TrazabilidadPanel` | Trazabilidad, con el historial de movimientos | Correcto |
| PAN-06 | `EtiquetasPanel` | Generador de etiquetas, con dos etiquetas | Correcto |
| PAN-07 | `AlertasPanel` | Alertas de stock, con dos avisos | Correcto |
| PAN-08 | `EquipoPanel` | Gestión de equipo, con la tabla de miembros | Correcto |
| PAN-09 | `AgendaPanel` | Agenda y turnos, con los días de la semana | Correcto |
| PAN-10 | `ChatPanel` | Chat, con los canales y mensajes directos | Correcto |

## Componentes reutilizables

| ID | Acción | Resultado |
|---|---|---|
| COM-01 | Pulsar y soltar dentro del botón | El contador aumenta una vez |
| COM-02 | Pulsar dentro y soltar fuera | El contador no aumenta |
| COM-03 | Deshabilitar e intentar activar | El contador no aumenta |
| COM-04 | Habilitar y volver a activar | Recupera el funcionamiento |
| COM-05 | Enfocar con Tab y activar con Espacio | El contador aumenta una vez |

## Informes

| ID | Comprobación | Resultado |
|---|---|---|
| INF-01 | Generar el informe de inventario | Se muestra en JRViewer con 5 filas y 213 unidades en total |
| INF-02 | Usar el zoom del visor | El informe cambia de tamaño |
| INF-03 | Generar el informe sin registros | Aparece «No hay registros para mostrar.» |
| INF-04 | Pulsar «Comprobar respuesta» | El contador aumenta y la ventana responde |

## Retirada de Ant

El repositorio ya no contiene `build.xml`, `manifest.mf`, `nbproject`, `lib` ni `dist`. Maven es el único sistema de construcción. Los apartados de `verificacion-dependencias.md` que hablan de mantener `lib` y Ant describen una fase anterior.

## Incidencias previas a la migración

- Los títulos de las ventanas muestran nombres internos, por ejemplo «StockScan SGA · jButton1» en la pantalla de acceso.
- La pantalla de acceso no da paso al resto de pantallas.
- `AgendaPanel` muestra el nombre StockScan, pero no el logotipo.

El procedimiento de compilación está en [compilacion-distribucion.md](compilacion-distribucion.md).
