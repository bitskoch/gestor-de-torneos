# Practica 8 - Cambios de modularidad (puntos 1 a 4)

## 1. Se elimina la fuga de `Partido`
- `Partido` pasa a `partido/modelo/` y deja de ser visible fuera del modulo.
- `PartidoApi.listarPartidos()` devuelve `PartidoResumen` (DTO inmutable) en lugar de la entidad.
- `clasificacion` tiene su propio modelo `modelo/ResultadoPartido` (solo ids y marcador).
  `TraductorDePartidos` es la capa anticorrupcion que traduce `PartidoResumen -> ResultadoPartido`.
- `ClasificadorLiguilla` (puerto de `partido`) ahora recibe `PartidoResumen`.
- `ClasificacionService.faseFinal()` entrega semifinales y final; los controladores de
  clasificacion ya no conocen a `PartidoApi`.

## 2. Los `*ApiController` no devuelven entidades
- `PartidoApiController` y `ClasificacionApiController` devuelven `PartidoResumen`.
- `EquipoApiController` usa el DTO `EquipoRespuesta` (via `EquipoService.listarRespuestas/existe/plantel`).
- El JSON publico no cambia (mismos nombres de campo), asi que Postman, OpenAPI y la SPA siguen igual.

## 3. Repositorios y `modelo/` en cada modulo
| Modulo | Repository | modelo/ |
|---|---|---|
| torneo | `TorneoRepository` (nuevo) | `Torneo` |
| equipo | `EquipoRepository` | `Equipo` |
| partido | `PartidoRepository` (nuevo) | `Partido` |
| usuario | `UsuarioRepository` (nuevo) | `Usuario` |
| clasificacion | no persiste | `ResultadoPartido` |

Los servicios ya no usan `JdbcTemplate`.

## 4. Reglas ArchUnit nuevas (`ArquitecturaModularTest`)
- Fuera de cada modulo solo se usa su contrato publico (torneo, equipo, partido, clasificacion, usuario).
- Los `*ApiController` no dependen de clases `..modelo..`.
- Solo el propio modulo usa sus `*Repository`.
- Ningun `*Service` usa `JdbcTemplate`.
- `clasificacion` no depende de `partido.modelo.Partido`.

## Decision de base de datos
BD unica con separacion **logica**: se mantienen las FK (`equipo -> torneo`, `partido -> equipo`) por
integridad referencial; el codigo nunca hace JOIN entre tablas de distintos modulos.
