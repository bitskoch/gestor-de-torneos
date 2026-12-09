# Gestor de Torneos

Aplicación web del curso de Ingeniería de Software II para organizar torneos deportivos. Permite crear torneos de liga o eliminatoria, inscribir equipos y jugadores, generar el calendario de partidos, registrar resultados y consultar la tabla de posiciones.

El proyecto usa Java 17, Spring Boot 3.2, Thymeleaf y Maven. Al arrancar, crea una base H2 en memoria y carga datos de demostración. Los cambios en la base se pierden al detener la aplicación.

## Requisitos

- JDK 17, Maven 3.9 o posterior y Git disponibles en el `PATH`.
- Si Maven no encuentra el JDK, configura `JAVA_HOME` con la ruta de instalación. `mvn -version` muestra qué versión de Java está usando Maven.

## Ejecutar en Windows

Abre PowerShell y ejecuta:

```powershell
java -version
mvn -version
git clone --branch pre-development https://github.com/bitskoch/gestor-de-torneos.git
Set-Location gestor-de-torneos
mvn spring-boot:run
```

## Ejecutar en Linux

Abre una terminal y ejecuta:

```bash
java -version
mvn -version
git clone --branch pre-development https://github.com/bitskoch/gestor-de-torneos.git
cd gestor-de-torneos
mvn spring-boot:run
```

Si ya clonaste el repositorio, abre su carpeta, ejecuta `git switch pre-development` y luego `mvn spring-boot:run`.

## Probar la aplicación

Abre [Gestor de Torneos](http://localhost:8083). En **Torneos**, cambia **Copa Verano** a `EN_CURSO`. En **Partidos**, genera el fixture y registra un resultado. Luego consulta **Clasificación**.

| Usuario de prueba | Contraseña |
| --- | --- |
| `admin` | `admin123` |
| `jose` | `1234` |

Para consultar los datos en la [consola H2](http://localhost:8083/h2-console), usa la URL JDBC `jdbc:h2:mem:torneosdb;DB_CLOSE_DELAY=-1`, el usuario `sa` y la contraseña `sa123`. Detén la aplicación con **Ctrl+C**.

## Ejecutar el JAR

Desde la raíz del proyecto, estos comandos funcionan tanto en PowerShell como en Linux:

```bash
mvn clean package
java -jar target/torneos.jar
```

Si el puerto 8083 está ocupado, inicia el JAR con `java -jar target/torneos.jar --server.port=8084` y abre [localhost:8084](http://localhost:8084).

## Estructura
```
src/main/java/com/torneos
├── torneo/         -> Jose   (Torneo, TorneoService, TorneoController)
├── equipo/         -> Daysi  (Equipo, EquipoService, EquipoController)
├── partido/        -> Alvaro (Partido, FixtureService, PartidoController)
├── clasificacion/  -> Luis   (FilaPosicion, ClasificacionService, ...)
├── usuario/        -> Luis   (Usuario, UsuarioService, AuthController)
└── common/         -> compartido (Home, manejo de errores)
src/main/resources  -> application.properties, schema.sql, data.sql, templates/
src/test/java       -> pruebas unitarias (misma estructura de paquetes)
```

## Practica 3 — Construccion automatica (Maven)
```powershell
mvn clean compile        # compila
mvn test                 # ejecuta pruebas + reporte JaCoCo (target\site\jacoco\index.html)
mvn clean package        # empaqueta target\torneos.jar
mvn clean install        # ciclo completo
```
El modelo de construccion es `pom.xml` (info del proyecto, compilador Java 17, dependencias, plugins).

## Jenkins — Pipeline CI

El `Jenkinsfile` compila el proyecto, ejecuta las pruebas con `mvn clean verify`, publica los resultados JUnit y archiva `target/torneos.jar`.

1. En **Manage Jenkins → Tools**, configura un JDK con el nombre `JDK17` y Java 17, y una instalacion Maven con el nombre `Maven3` (Maven 3.9 o posterior).
2. Crea un job **Pipeline** y selecciona **Pipeline script from SCM**.
3. Selecciona **Git**, usa `https://github.com/bitskoch/gestor-de-torneos.git`, configura la rama `development` y deja `Jenkinsfile` como *Script Path*.
4. Guarda y selecciona **Build Now**. El servicio de Jenkins debe poder acceder al JDK y Maven configurados.

## Practica 6 — ZAP
Con la app corriendo en el puerto 8083: ZAP → Quick Start → Automated Scan → `http://localhost:8083` → Attack → Informe → Generar informe.


## Practica 7 — SonarQube
```powershell
# 1) levantar SonarQube (http://localhost:9000, admin/admin) y crear el proyecto "torneos" + token
mvn clean test
sonar-scanner -Dsonar.token=TU_TOKEN        # usa sonar-project.properties
```
Guardar el reporte antes y depues de refactorizar

## Flujo de Git

- `master` contiene las versiones estables y `development` es la rama de integración del equipo.
- `pre-development` permite probar la integración de cambios antes de incorporarlos a `development`.
- Cada persona trabaja en una rama `feature/<modulo>-<tema>` y abre un pull request hacia `development`.
- Los commits pueden referenciar el issue correspondiente, por ejemplo `Extraer método de validación. Fix #12`.
