# Tarjetas para GitHub Projects (plantilla KANBAN)

**Columnas:** `TO-DO` · `CURRENT ITERATION` · `IN PROGRESS` · `FIX VALIDATION` · `DONE`
**Etiquetas:** `bug` · `code smell` · `vulnerability` · `enhancement`

Crear cada tarjeta, convertirla en Issue y usar su numero en el commit (`... Fix #N`).

## Pre-requisitos (Jose)
| Titulo | Etiqueta | Resp. | Duracion |
|---|---|---|---|
| Configurar Maven y documentar tutorial de build (P3) | enhancement | Jose | 2 h |
| Instalar SonarQube + SonarScanner y generar reporte ANTES | enhancement | Jose | 2 h |
| Escaneo ZAP y reporte de seguridad (P6) | enhancement | Jose | 2 h |
| Revision manual de codigo (SonarQube + manual) | enhancement | Todos | 3 h |

## Daysi
| Titulo | Etiqueta | Duracion |
|---|---|---|
| Corregir SQL Injection en `EquipoService.buscarPorNombre` | vulnerability | 1 h |
| Corregir XSS reflejado en `equipos.html` | vulnerability | 30 min |
| Extract Method en `validarDatos` | code smell | 1 h |
| Extraer politica de inscripcion de `registrar` (Extract Class) | code smell | 2 h |
| Reemplazar numeros magicos por constantes | code smell | 30 min |
| Aceptar tildes en nombres de equipo | bug | 30 min |
| Pruebas unitarias para `registrar` y `agregarJugador` (TDD) | enhancement | 2 h |

## Alvaro
| Titulo | Etiqueta | Duracion |
|---|---|---|
| Dividir `generarFixture` en `generarLiga` / `generarEliminatoria` | code smell | 2 h |
| Eliminar duplicacion del INSERT de partidos | code smell | 30 min |
| Corregir algoritmo de jornadas (round-robin real) | bug | 2 h |
| Aplicar Strategy para formatos de torneo (OCP) | code smell | 2 h |
| Validar existencia de partido en `registrarResultado` | bug | 30 min |
| Reemplazar `System.out.println` por Logger | code smell | 15 min |
| Pruebas unitarias para fixture y resultados (TDD) | enhancement | 2 h |

## Luis
| Titulo | Etiqueta | Duracion |
|---|---|---|
| Corregir SQL Injection en login | vulnerability | 1 h |
| Hashear contrasenas con BCrypt | vulnerability | 1 h |
| Eliminar credenciales hardcodeadas (admin/admin123) | vulnerability | 30 min |
| Eliminar duplicacion local/visitante en `construirTabla` | code smell | 1 h |
| Constantes `PUNTOS_VICTORIA` / `PUNTOS_EMPATE` | code smell | 15 min |
| Mostrar equipos sin partidos en la tabla | bug | 1 h |
| Pruebas unitarias para tabla y login (TDD) | enhancement | 2 h |

## Jose
| Titulo | Etiqueta | Duracion |
|---|---|---|
| Polimorfismo para formatos de torneo (`FormatoTorneo`) | code smell | 2 h |
| Extract Class: `TorneoValidator` y `TorneoReportBuilder` | code smell | 2 h |
| Simplificar `cambiarEstado` con mapa de transiciones | code smell | 1 h |
| Cambiar `th:utext` por `th:text` en `error-msg.html` | vulnerability | 15 min |
| Deshabilitar consola H2 y externalizar password | vulnerability | 30 min |
| Reporte SonarQube DESPUES + tabla de entregables | enhancement | 2 h |

## Orden sugerido de trabajo
1. **Dia 1** — Jose sube el proyecto, crea ramas y Kanban. Todos clonan `development` y verifican `mvn clean package`.
2. **Dia 2** — P3 (tutorial/captura de build) y P5 (grafo, complejidad, casos de prueba por persona).
3. **Dia 3** — P6: ZAP sobre la app; cada uno analiza las alertas de su modulo.
4. **Dia 4** — P7: reporte SonarQube "antes", revision manual, tareas en el Kanban.
5. **Dia 5-6** — Cada quien: pruebas (TDD) -> refactor -> commit `Fix #N` -> mover tarjeta.
6. **Dia 7** — Reporte "despues", tabla final, evidencias (URLs de tareas y commits).
