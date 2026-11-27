# Gestion de Torneos — Ingenieria de Software II


Stack: Java 17 · Spring Boot 3.2 · Maven · Thymeleaf · H2 (en memoria) · JUnit 5 · JaCoCo.

Los comandos de esta guía están escritos para PowerShell en Windows. Ejecútalos desde la carpeta raíz del proyecto.

## Requisitos
- JDK 17 y Maven 3.9+ (`java -version`, `mvn -version`)
- Git
- (P6) OWASP ZAP · (P7) SonarQube 9.9.7 LTS + SonarScanner + SonarLint en el IDE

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

## Ejecutar
```powershell
java -jar .\target\torneos.jar --server.port=8083
```
App: http://localhost:8083 · Consola H2: http://localhost:8083/h2-console (jdbc:h2:mem:torneosdb, sa / sa123)

Flujo de demo: Torneos → cambiar "Copa Verano" a EN_CURSO → Partidos → Generar fixture → registrar resultados → Clasificacion.
Usuarios de prueba: `admin/admin123`, `jose/1234`.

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
- `master`: solo versiones estables. `development`: integracion del equipo.
- Cada persona trabaja en `feature/<modulo>-<tema>` y abre Pull Request hacia `development`.
- Commits descriptivos referenciando el issue: `Extraer metodo de validacion. Fix #12`.

```powershell
# Ejecutar una sola vez para este repositorio
git init
git add .
git commit -m "Proyecto base: gestion de torneos"
git branch -M master
$repoUrl = "https://github.com/bitskoch/gestor-de-torneos.git"
git remote add origin $repoUrl
git push -u origin master
git switch -c development
git push -u origin development
```
