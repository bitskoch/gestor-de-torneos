# Gestor de Torneos

## Informe final de Ingeniería de Software II

### Integrantes

- HUAYNASI MAMANI JOSE LUIS
- DAYSI JARA ARISACA

El Gestor de Torneos permite crear torneos de liga o eliminatoria, inscribir equipos y jugadores, generar calendarios, registrar marcadores y consultar la tabla de posiciones. El visitante puede consultar los resultados y gestionar inscripciones. El organizador inicia sesión para crear torneos, cambiar su estado, generar el calendario y registrar marcadores.

El rediseño consolidó un **monolito modular**. Los módulos separan las reglas de negocio del acceso a datos y se comunican mediante interfaces Java y objetos de transferencia de datos (DTO). La interfaz web y la API REST se ejecutan juntas en Spring Boot, con persistencia en MySQL.

## Cómo ejecutar el software

### 1. Instalar requisitos y clonar el repositorio

Instala **JDK 17 o superior**, **Maven 3.9 o posterior**, **Git** y **MySQL Server**. Comprueba que MySQL esté iniciado y que Maven use el JDK correcto. Los siguientes comandos funcionan en PowerShell y en Bash.

```bash
java -version
mvn -version
git clone --branch master https://github.com/bitskoch/gestor-de-torneos.git
cd gestor-de-torneos
```

Si ya tienes el repositorio, abre su carpeta y ejecuta `git switch master`. Para iniciar una instalación ya configurada, basta con volver a proporcionar las variables necesarias y ejecutar Maven desde la raíz del proyecto.

### 2. Preparar MySQL

En una instalación nueva, abre el cliente MySQL o MySQL Workbench con una cuenta administradora. Sustituye la contraseña de ejemplo antes de ejecutar el SQL.

```sql
CREATE DATABASE torneos CHARACTER SET utf8mb4;
CREATE USER 'torneos_app'@'localhost' IDENTIFIED BY 'CAMBIA_ESTA_CONTRASEÑA';
GRANT ALL PRIVILEGES ON torneos.* TO 'torneos_app'@'localhost';
```

Flyway crea las tablas y aplica las migraciones al iniciar la aplicación. Si tu base y tu usuario ya existen, reutilízalos.

| Variable | Cuándo configurarla |
| --- | --- |
| `DB_PASSWORD` | Contraseña del usuario MySQL de la aplicación. |
| `DB_USER` | Si el usuario MySQL es distinto de `torneos_app`. |
| `DB_URL` | Si la conexión difiere de `jdbc:mysql://localhost:3306/torneos`. |
| `ORGANIZADOR_USUARIO` y `ORGANIZADOR_CLAVE` | Para crear la cuenta inicial del organizador. La clave debe tener al menos 12 caracteres y ocupar hasta 72 bytes. Tras crear la cuenta, puedes omitirlas. |
| `JWT_SECRET` | Opcional. Usa una clave de al menos 32 bytes para que la firma se mantenga entre reinicios. Si se omite, la aplicación genera una clave al arrancar y los tokens anteriores dejan de ser válidos al reiniciar. |

### 3. Iniciar Spring Boot en tu sistema

**Windows (PowerShell)**

```powershell
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Contraseña MySQL de torneos_app' -AsSecureString)).Password

# Solo para crear la cuenta inicial
$env:ORGANIZADOR_USUARIO = 'organizador'
$env:ORGANIZADOR_CLAVE = [System.Net.NetworkCredential]::new('', (Read-Host 'Contraseña del organizador' -AsSecureString)).Password

mvn spring-boot:run
```

**Linux (Bash)**

```bash
read -rsp 'Contraseña MySQL de torneos_app: ' DB_PASSWORD
echo
export DB_PASSWORD

# Solo para crear la cuenta inicial
export ORGANIZADOR_USUARIO='organizador'
read -rsp 'Contraseña del organizador: ' ORGANIZADOR_CLAVE
echo
export ORGANIZADOR_CLAVE

mvn spring-boot:run
```

### 4. Abrir la aplicación

Cuando aparezca `Started TorneosApplication`, abre la [interfaz web](http://localhost:8083/app/index.html). También puedes comprobar [la lista pública de torneos en JSON](http://localhost:8083/api/v1/torneos) o explorar la API en [Swagger UI](http://localhost:8083/swagger-ui.html). Si la base es nueva, crea un torneo desde la interfaz con la cuenta del organizador. Una instalación nueva comienza con la base vacía, además de la cuenta inicial si la configuraste.


## Crear y gestionar un torneo

1. En [Gestor de Torneos](http://localhost:8083/app/index.html), inicia sesión con la cuenta de organizador y crea un torneo de tipo **LIGA** con un cupo de dos a ocho equipos.
2. En **Equipos**, inscribe al menos dos equipos en ese torneo. Puedes agregar jugadores y consultar sus dorsales con **Ver plantel**.
3. Cuando termine la inscripción, cambia el torneo a **EN CURSO**. En **Partidos**, elige el torneo, genera el calendario y registra los marcadores.
4. En **Resultados**, elige el torneo para consultar la tabla de posiciones y los cruces de la fase final. Cualquier visitante puede abrir esta pantalla.

En la liguilla, el sorteo determina el calendario y todos juegan una vez contra cada rival. Una victoria vale tres puntos y un empate vale uno. La clasificación desempata por diferencia de goles y luego por nombre de equipo.

Al completar la liguilla, los cuatro primeros pasan a semifinales. El primero juega contra el cuarto y el segundo contra el tercero. Con dos o tres equipos, los dos primeros pasan directamente a la final. Las semifinales y la final requieren un marcador con ganador. El diagrama público muestra los cruces, resultados y campeón.

## Ejecutar el JAR

Desde la raíz del proyecto y con las mismas variables de conexión de MySQL configuradas, ejecuta:

```bash
mvn clean package
java -jar target/torneos.jar
```

Si el puerto 8083 está ocupado, inicia el JAR con `java -jar target/torneos.jar --server.port=8084` y abre [localhost:8084](http://localhost:8084).

## Stack tecnológico

| Área | Tecnología | Uso en el proyecto |
| --- | --- | --- |
| Interfaz web | HTML, CSS, JavaScript y Thymeleaf | SPA que consume la API con Fetch y vistas renderizadas por el servidor. |
| Backend | Java 17, Spring Boot 3.2.5 y Spring MVC | Servicios de negocio y controladores HTTP. |
| Autenticación | Spring Security, JWT y BCrypt | Autenticación de organizadores, autorización de operaciones y almacenamiento de hashes de contraseña. |
| Persistencia | MySQL, MySQL Connector/J, Spring JDBC y Flyway | Datos persistentes, consultas SQL por repositorio y migraciones del esquema. |
| Contrato HTTP | OpenAPI 3 y Swagger UI con springdoc | Especificación y exploración de la API REST. |
| Construcción e integración | Maven, Git, GitHub, GitHub Projects y Jenkins | Empaquetado del JAR, historial, seguimiento de tareas y ejecución del pipeline. |
| Pruebas | JUnit 5, Spring Boot Test, MockMvc, Mockito, H2, ArchUnit y Selenium | Pruebas de servicios y controladores, validación de límites entre módulos y prueba de navegador en Chrome. |
| Aceptación y calidad | Postman, JMeter, JaCoCo, SonarQube y ZAP | Escenarios BDD, medición de rendimiento, cobertura, análisis estático y revisión pasiva de seguridad. |

## Arquitectura modular

### División del dominio y entidades principales

| Módulo | Responsabilidad en el negocio | Entidad o modelo |
| --- | --- | --- |
| **Torneo** | Define el formato, el cupo y el estado de la competición. | `Torneo` |
| **Equipo** | Inscribe equipos en un torneo y administra sus planteles. | `Equipo`, `Jugador` |
| **Partido** | Genera el calendario, registra los marcadores y gestiona los cruces. | `Partido` |
| **Clasificación** | Calcula puntos y posiciones a partir de los marcadores. | `ResultadoPartido` y `FilaPosicion` son modelos de cálculo y consulta. |
| **Usuario** | Gestiona las cuentas y autentica al organizador. | `Usuario` |

### Comunicación entre módulos

- **Módulo compartido.** El paquete [`common`](src/main/java/com/torneos/common) reúne configuración OpenAPI, manejo de errores HTTP y el controlador de inicio. Las reglas de inscripción, fixture y puntuación viven en sus módulos de negocio.
- **Datos y API internas.** `TorneoApi`, `EquipoApi` y `PartidoApi` son interfaces Java. Por ejemplo, Clasificación consulta `PartidoApi`, recibe objetos `PartidoResumen` y los convierte en su propio modelo `ResultadoPartido`. El navegador usa la [API REST documentada en OpenAPI](docs/openapi.yaml) mediante HTTP. Cada módulo con persistencia accede a MySQL mediante su repositorio.
- **Composición de una petición.** Spring Boot detecta los componentes e inyecta las implementaciones de las interfaces. Spring MVC dirige cada petición al controlador correspondiente, y el servicio del caso de uso coordina los módulos que necesita. Los módulos quedan disponibles desde el arranque. Las reglas de negocio determinan cuándo se puede ejecutar una operación.

Por ejemplo, al solicitar **Generar fixture**, el [controlador de Partido](src/main/java/com/torneos/partido/PartidoApiController.java) llama a [`FixtureService`](src/main/java/com/torneos/partido/FixtureService.java). El servicio usa `TorneoApi` para comprobar que el torneo esté **EN CURSO**, consulta a `EquipoApi` para obtener los inscritos y guarda los encuentros con `PartidoRepository`.

```mermaid
flowchart LR
    SPA["Aplicación web"] -->|"POST /api/v1/torneos/{id}/partidos/generar"| C["PartidoApiController"]
    C --> F["FixtureService"]
    F -->|"Consulta el torneo"| T["TorneoApi → TorneoService"]
    F -->|"Consulta los inscritos"| E["EquipoApi → EquipoService"]
    F -->|"Guarda los encuentros"| R["PartidoRepository"]
    R --> DB[("MySQL")]
```

Las [reglas de ArchUnit](src/test/java/com/torneos/ArquitecturaModularTest.java) verifican estos límites. Por ejemplo, una prueba falla si Clasificación empieza a depender de la entidad interna `partido.modelo.Partido`.

## Estructura
```
src/main/java/com/torneos/   Módulos de negocio y paquete compartido common
src/main/resources/
├── static/app/             SPA de torneos, equipos, partidos y resultados
├── templates/              Vistas Thymeleaf
├── db/migration/           Migraciones MySQL de Flyway
└── application.properties  Configuración del servidor y de la conexión
src/test/java/               Pruebas unitarias, de integración, ArchUnit y Selenium
docs/                        OpenAPI, escenarios BDD y colecciones Postman
qa/jmeter/                   Plan de rendimiento
```
Reglas de modularidad (verificadas por `ArquitecturaModularTest`):
- De otro modulo solo se usa su **contrato publico** (interfaz `*Api` y sus DTOs); ninguna otra clase es visible.
- Las entidades (`modelo/`) nunca salen de su modulo ni aparecen en los `*ApiController`: la API publica DTOs.
- El SQL vive solo en los `*Repository` de cada modulo; los servicios no usan `JdbcTemplate`.
- Base de datos unica con separacion logica: ningun modulo consulta las tablas de otro.

## Construccion automatica (Maven)
```powershell
mvn clean compile        # compila
mvn test                 # ejecuta pruebas + reporte JaCoCo (target\site\jacoco\index.html)
mvn clean package        # empaqueta target\torneos.jar
mvn clean install        # ciclo completo
```
El modelo de construccion es `pom.xml` (info del proyecto, compilador Java 17, dependencias, plugins).

## Jenkins

Las etapas **ZAP pasivo** y **SonarQube** se ejecutan por defecto. En el agente Windows, agrega `zap.bat` y `sonar-scanner.bat` al `PATH`, deja la aplicación de prueba en `http://localhost:8083` y configura en Jenkins la credencial **Secret text** `sonarqube-token`. ZAP aplica el [plan pasivo](qa/zap/pasivo.yaml) y archiva el informe HTML. SonarQube espera el resultado del Quality Gate. Puedes desactivar cualquiera de estas etapas para un build desde **Build with Parameters**.

El `Jenkinsfile` ejecuta las pruebas de Maven y, en la etapa **Selenium**, abre Chrome sin interfaz para iniciar sesión como organizador, crear un torneo y comprobar que sigue en la lista al recargar. La prueba inicia la aplicación en un puerto dinámico con una base H2 temporal. Jenkins publica los resultados JUnit y archiva `target/torneos.jar`.

1. En **Manage Jenkins → Tools**, configura un JDK con el nombre `JDK17` y Java 17, y una instalacion Maven con el nombre `Maven3` (Maven 3.9 o posterior).
2. Crea un job **Pipeline** y selecciona **Pipeline script from SCM**.
3. Selecciona **Git**, usa `https://github.com/bitskoch/gestor-de-torneos.git`, configura el *Branch Specifier* como `*/master` y deja `Jenkinsfile` como *Script Path*.
4. Instala Chrome en el agente Windows de Jenkins. La cuenta del agente debe poder abrir Chrome y disponer del ChromeDriver compatible, que Selenium Manager puede descargar si tiene acceso a Internet.
5. Guarda y selecciona **Build Now**. Revisa la etapa **Selenium** y el resultado de `TorneoSeleniumIT` en **Test Result**.

Para ejecutar esa misma prueba en local:

```powershell
mvn "-Dtest=TorneoSeleniumIT" test
```

## Rendimiento con JMeter

El plan [consultar-torneos.jmx](qa/jmeter/consultar-torneos.jmx) ejecuta 25 peticiones a `GET /api/v1/torneos` con cinco usuarios virtuales y verifica HTTP 200 en cada respuesta.

Con la aplicación de prueba en `localhost:8083`, ejecuta desde la raíz del repositorio:

```powershell
jmeter.bat -n -t qa/jmeter/consultar-torneos.jmx -l target/jmeter-torneos-local.jtl
```

Usa un archivo JTL nuevo por ejecución. La etapa **Rendimiento JMeter** requiere `jmeter.bat` en el PATH del agente Windows y la aplicación de prueba disponible en el puerto 8083 del agente. Jenkins archiva el JTL y el log y marca la etapa como fallida si faltan muestras o alguna solicitud falla.

## Seguridad con ZAP

Con la aplicación de prueba en el puerto 8083, abre ZAP en modo seguro y visita la SPA y `/api/v1/torneos` mediante su navegador integrado. Espera a que termine la cola de análisis pasivo y genera el informe HTML para el sitio local desde **Report → Generate Report**.

El [informe ZAP de la aplicación local](https://github.com/bitskoch/gestor-de-torneos/blob/be4e1db/output/zap/gestor-torneos-zap.html) documenta las alertas observadas en cinco respuestas GET públicas.


## SonarQube

Con SonarQube disponible en el servidor indicado en [sonar-project.properties](sonar-project.properties), ejecuta desde PowerShell:

```powershell
mvn clean test
$env:SONAR_TOKEN = [System.Net.NetworkCredential]::new('', (Read-Host 'Token de SonarQube' -AsSecureString)).Password
sonar-scanner
Remove-Item Env:SONAR_TOKEN
```

## Resultados de validación

- La ejecución #4 de Jenkins terminó correctamente con 61 pruebas de Maven y el escenario Selenium de inicio de sesión y creación de un torneo.
- La carpeta de equipos y jugadores se ejecutó en Postman con 10 de 10 verificaciones aprobadas. Los escenarios están en [docs/bdd](docs/bdd) y las colecciones en [docs/postman](docs/postman).
- JMeter completó las 25 consultas HTTP 200 en Jenkins. En la ejecución local registrada, el promedio fue de 3,24 ms.
- El análisis de SonarQube aprobó el Quality Gate y registró 82,6 % de cobertura en el [reporte versionado](reporte_sonarqube.json). La revisión pasiva de ZAP documentó la falta de una cabecera CSP en la SPA.

