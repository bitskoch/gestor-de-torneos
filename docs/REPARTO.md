# Reparto del equipo y catalogo de issues intencionales

| Integrante | Rol | Modulo | Archivos principales |
|---|---|---|---|
| **Jose** | Lider | Torneos + Build + SonarQube/Kanban | `torneo/*`, `pom.xml`, `sonar-project.properties` |
| **Daysi** | Dev | Equipos y jugadores | `equipo/*` |
| **Alvaro** | Dev | Partidos y fixture | `partido/*` |
| **Luis** | Dev | Clasificacion y usuarios | `clasificacion/*`, `usuario/*` |

## Responsabilidades por practica

| | P3 Build | P5 Pruebas (grafo + complejidad + CP) | P6 Seguridad (ZAP) | P7 Refactoring |
|---|---|---|---|---|
| **Jose** | pom.xml, tutorial, captura BUILD SUCCESS | `TorneoService.cambiarEstado()` | Ejecuta ZAP y genera informe | SonarQube antes/despues, Kanban, tabla final |
| **Daysi** | Revisa dependencias del pom | `EquipoService.validarDatos()` | Analiza alertas de equipos (SQLi, XSS) | Refactoriza `equipo/*` |
| **Alvaro** | Verifica empaquetado del .jar | `FixtureService.generarFixture()` (rama LIGA) | Analiza alertas de partidos | Refactoriza `partido/*` |
| **Luis** | Configura JaCoCo/tests en pom | `ClasificacionService.construirTabla()` | Analiza alertas de login | Refactoriza `clasificacion/*` y `usuario/*` |

---

## Catalogo de issues sembrados (para la tabla de entregables de la P7)

> La revision manual debe **encontrar mas** que estos. Documenten tambien lo que SonarQube NO detecte.

### Jose — `torneo/`
| # | Smell / Bug / Vuln. | Ubicacion | Prioridad | Estrategia | Categoria | Descripcion |
|---|---|---|---|---|---|---|
| J1 | if/else por tipo de torneo | `TorneoService.calcularNumeroPartidos` | Media | Replace Conditional with Polymorphism (`FormatoTorneo`) | SOLID (OCP) | Cada formato nuevo obliga a editar el metodo |
| J2 | Clase con multiples responsabilidades | `TorneoService` (CRUD + validacion + reporte) | Alta | Extract Class (`TorneoValidator`, `TorneoReportBuilder`) | SOLID (SRP) | Persistencia, reglas y reportes mezclados |
| J3 | Condicionales anidados | `TorneoService.cambiarEstado` | Media | Simplify Conditional Expressions (mapa de transiciones) | Clean Code | if/else anidado de 3 niveles |
| J4 | Numeros magicos (2, 64, 4, 6) | `crear`, `calcularNumeroPartidos` | Baja | Extract Constant | Clean Code | Valores sin nombre |
| J5 | `System.out.println` | `crear` | Baja | Reemplazar por Logger SLF4J | Clean Code | Logging inadecuado |
| J6 | Duplicacion de RowMapper | `listar`, `buscar` | Baja | Extract Method / constante `RowMapper` | Clean Code | Mismo mapeo copiado |
| J7 | Concatenacion de strings en bucle | `generarResumen` | Baja | StringBuilder / `String.format` | Clean Code | Construccion ineficiente |
| J8 | XSS | `templates/error-msg.html` (`th:utext`) | Alta | Usar `th:text` | Vulnerabilidad (CWE-79) | Contenido sin escapar |

### Daysi — `equipo/`
| # | Smell / Bug / Vuln. | Ubicacion | Prioridad | Estrategia | Categoria | Descripcion |
|---|---|---|---|---|---|---|
| D1 | **SQL Injection** | `EquipoService.buscarPorNombre` | Alta | Consulta parametrizada (`?`) | Vulnerabilidad (CWE-89) | `LIKE '%" + q + "%'` — probar `' OR '1'='1` |
| D2 | XSS reflejado | `templates/equipos.html` (`th:utext="${q}"`) | Alta | `th:text` | Vulnerabilidad (CWE-79) | La busqueda se refleja sin escapar |
| D3 | Metodo con muchas validaciones | `validarDatos` | Media | Extract Method (`validarNombre`, `validarCiudad`) | Clean Code | Complejidad ciclomatica alta |
| D4 | Metodo largo, multiples consultas | `registrar` | Media | Extract Method + Extract Class (`InscripcionPolicy`) | SOLID (SRP) | Valida torneo, cupo y duplicados en un solo metodo |
| D5 | Numeros magicos (3, 30, 40, 99, 25) | `validarDatos`, `agregarJugador` | Baja | Extract Constant | Clean Code | Limites hardcodeados |
| D6 | Consultas repetidas al mismo torneo | `registrar` (2 queries a `torneo`) | Baja | Una sola consulta / Extract Method | Clean Code | Doble acceso a BD |
| D7 | Bug: nombre con tildes rechazado | `validarDatos` (regex) | Media | Corregir regex (`\p{L}`) | Bug | "Peñarol" no es valido |

### Alvaro — `partido/`
| # | Smell / Bug / Vuln. | Ubicacion | Prioridad | Estrategia | Categoria | Descripcion |
|---|---|---|---|---|---|---|
| A1 | Metodo largo (Long Method) | `FixtureService.generarFixture` | Alta | Extract Method (`generarLiga`, `generarEliminatoria`) | Clean Code | ~50 lineas, varias responsabilidades |
| A2 | Codigo duplicado | INSERT repetido en ramas LIGA/ELIMINATORIA | Media | Extract Method (`insertarPartido`) | Clean Code | Misma sentencia copiada |
| A3 | if/else por formato | `generarFixture` | Media | Replace Conditional with Polymorphism / Strategy | SOLID (OCP) | Agregar GRUPOS requiere modificar el metodo |
| A4 | **Bug de jornadas** | rama LIGA (`total % 2 == 0`) | Alta | Algoritmo round-robin real | Bug | Un equipo puede jugar 2 veces en la misma jornada |
| A5 | `UnsupportedOperationException` para GRUPOS | `generarFixture` | Media | Implementar o validar al crear | Bug | Formato permitido en Torneos pero no generable |
| A6 | `System.out.println` | `generarFixture` | Baja | Logger | Clean Code | Logging inadecuado |
| A7 | Falta validar que el partido exista | `registrarResultado` | Media | Verificar filas afectadas | Bug | Update silencioso sobre id inexistente |
| A8 | Magic numbers (30, 2) | `registrarResultado`, `generarFixture` | Baja | Extract Constant | Clean Code | Limites sin nombre |

### Luis — `clasificacion/` y `usuario/`
| # | Smell / Bug / Vuln. | Ubicacion | Prioridad | Estrategia | Categoria | Descripcion |
|---|---|---|---|---|---|---|
| L1 | **SQL Injection en login** | `UsuarioService.login` | Alta | Consulta parametrizada | Vulnerabilidad (CWE-89) | Probar usuario `' OR '1'='1' --` |
| L2 | **Contrasenas en texto plano** | `UsuarioService.registrar` + `data.sql` | Alta | Hash con BCrypt | Vulnerabilidad (CWE-256) | Credenciales expuestas |
| L3 | **Credenciales hardcodeadas** | `UsuarioService.login` (admin/admin123) | Alta | Eliminar; usar configuracion/BD | Vulnerabilidad (CWE-798) | Backdoor en el codigo |
| L4 | Codigo duplicado local/visitante | `construirTabla` | Media | Extract Method (`obtenerFila`, `registrarResultado`) | Clean Code | Misma logica para local y visitante |
| L5 | Metodo largo | `construirTabla` | Media | Extract Method / Extract Class (`TablaBuilder`) | Clean Code | Hace acumulacion, puntos y orden |
| L6 | Numeros magicos (3, 1) | `construirTabla` | Baja | Constantes `PUNTOS_VICTORIA`, `PUNTOS_EMPATE` | Clean Code | Regla de negocio escondida |
| L7 | **Bug: equipos sin partidos no aparecen** | `calcular` / `construirTabla` | Media | Inicializar tabla con todos los equipos | Bug | Tabla incompleta al inicio del torneo |
| L8 | Feature Envy / Move Method | `FilaPosicion` (la logica de puntos esta en el servicio) | Baja | Move Method (`FilaPosicion.registrarVictoria()`) | Clean Code | El objeto de datos no tiene comportamiento |

### Transversales (Jose coordina)
| # | Issue | Estrategia |
|---|---|---|
| T1 | Consola H2 habilitada + password en `application.properties` | Deshabilitar / variables de entorno (CWE-798) |
| T2 | Sin CSRF, sin cabeceras de seguridad (CSP, anti-clickjacking) | Spring Security + cabeceras (alertas tipicas de ZAP) |
| T3 | Sin autenticacion real (el login no crea sesion) | Spring Security |
| T4 | Capas mezcladas: SQL en servicios | Extract Interface -> `Repository` por entidad (DIP) |
| T5 | `ClasificacionService` depende de `FixtureService` | Dependency Inversion (interfaz `PartidoRepository`) |

---

## Que probar en P5 (casos de prueba por grafo de flujo)

| Responsable | Metodo | Por que sirve |
|---|---|---|
| Jose | `cambiarEstado` | Condicionales anidados: 4 caminos |
| Daysi | `validarDatos` | Cadena de if: complejidad ciclomatica ~ 8 |
| Alvaro | `generarFixture` | Bucles anidados + decisiones |
| Luis | `construirTabla` | Bucle + if/else if/else + nulls |

> Para P5 usen la plantilla: ID CP · Camino en el grafo (1-2-3...) · Valores de prueba · Resultado esperado.
