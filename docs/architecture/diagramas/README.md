# Diagramas de arquitectura y modelo E/R exportados

Exportación a SVG y PNG de los diagramas Mermaid del proyecto, tal como pide el apartado 2 del SOW (incidencia INC-10 de la verificación de la DoD, #214).

El código Mermaid sigue siendo la fuente. Si se modifica un diagrama, hay que volver a exportarlo.

| Diagrama | Fuente (Mermaid) | SVG | PNG |
|---|---|---|---|
| Visión general de la arquitectura | [ArquitecturaFrontend.md](../ArquitecturaFrontend.md), apartado 1 | [SVG](vision-general-arquitectura.svg) | [PNG](vision-general-arquitectura.png) |
| Flujo de comunicación en StockScanE | [ArquitecturaFrontend.md](../ArquitecturaFrontend.md), apartado 4.1 | [SVG](flujo-comunicacion-escritorio.svg) | [PNG](flujo-comunicacion-escritorio.png) |
| Comunicación entre componentes del backend | [ArquitecturaBackend.md](../ArquitecturaBackend.md), apartado 4 | [SVG](backend-comunicacion-componentes.svg) | [PNG](backend-comunicacion-componentes.png) |
| Flujo de consulta del inventario | [ArquitecturaBackend.md](../ArquitecturaBackend.md), apartado 7 | [SVG](backend-flujo-consulta-inventario.svg) | [PNG](backend-flujo-consulta-inventario.png) |
| Flujo de registro de movimientos | [ArquitecturaBackend.md](../ArquitecturaBackend.md), apartado 8 | [SVG](backend-flujo-registro-movimientos.svg) | [PNG](backend-flujo-registro-movimientos.png) |
| E/R, bloque 1: inventario | [docs/database/diagramas](../../database/diagramas) | [SVG](er-bloque1-inventario.svg) | [PNG](er-bloque1-inventario.png) |
| E/R, bloque 2: equipo y comunicación | [docs/database/diagramas](../../database/diagramas) | [SVG](er-bloque2-equipo-comunicacion.svg) | [PNG](er-bloque2-equipo-comunicacion.png) |

## Cómo volver a exportar

Con Node.js instalado, desde la raíz del repositorio:

```bash
npx -p @mermaid-js/mermaid-cli mmdc -i diagrama.mmd -o docs/architecture/diagramas/diagrama.svg -b white
npx -p @mermaid-js/mermaid-cli mmdc -i diagrama.mmd -o docs/architecture/diagramas/diagrama.png -b white -s 2
```

`diagrama.mmd` es un archivo temporal con el bloque Mermaid copiado del documento fuente.

El E/R del bloque 2 se exporta con el diseño ELK para que las etiquetas de las relaciones no se solapen con las tablas. Hay que añadir `-c elk.json`, donde `elk.json` contiene `{"layout":"elk"}`.
