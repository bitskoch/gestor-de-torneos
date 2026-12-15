# Gestor de Torneos

Aplicación web del curso de Ingeniería de Software II para organizar torneos deportivos. Permite crear torneos de liga o eliminatoria, inscribir equipos y jugadores, generar el calendario de partidos, registrar resultados y consultar la tabla de posiciones.

El proyecto usa Java 17, Spring Boot 3.2, Thymeleaf y Maven. Los registros se guardan en MySQL y se conservan entre reinicios. Las pruebas usan H2 en memoria.

## Requisitos

- JDK 17, Maven 3.9 o posterior y Git disponibles en el `PATH`.
- Si Maven no encuentra el JDK, configura `JAVA_HOME` con la ruta de instalación. `mvn -version` muestra qué versión de Java está usando Maven.

## Preparar MySQL

Conéctate a MySQL con una cuenta administradora y ejecuta este SQL para una instalación local. Sustituye la contraseña de ejemplo.

```sql
CREATE DATABASE torneos CHARACTER SET utf8mb4;
CREATE USER 'torneos_app'@'localhost' IDENTIFIED BY 'CAMBIA_ESTA_CONTRASEÑA';
GRANT ALL PRIVILEGES ON torneos.* TO 'torneos_app'@'localhost';
```

Flyway crea las tablas al iniciar la aplicación. El permiso se limita a la base del proyecto e incluye los cambios de esquema que ejecuta Flyway. Configura las credenciales en tu terminal antes del arranque. Usa `DB_URL` si el servidor o el nombre de la base difieren de `jdbc:mysql://localhost:3306/torneos`. El usuario por defecto es `torneos_app` y se puede cambiar con `DB_USER`.

Para crear el primer organizador, configura `ORGANIZADOR_USUARIO` y `ORGANIZADOR_CLAVE`. La clave debe tener al menos 12 caracteres y ocupar hasta 72 bytes. El primer arranque guarda su hash. Estas variables de organizador se pueden quitar tras crear la cuenta. Guarda las contraseñas fuera del repositorio.

## Ejecutar en Windows

Abre PowerShell y ejecuta:

```powershell
java -version
mvn -version
git clone --branch pre-development https://github.com/bitskoch/gestor-de-torneos.git
Set-Location gestor-de-torneos
$env:DB_PASSWORD = "TU_CLAVE_MYSQL"
$env:ORGANIZADOR_USUARIO = "organizador"
$env:ORGANIZADOR_CLAVE = "TU_CLAVE_DE_ORGANIZADOR"
mvn spring-boot:run
```

### Volver a iniciar el proyecto en PowerShell

Si ya configuraste MySQL y creaste la cuenta del organizador, abre PowerShell y ejecuta los siguientes comandos. Ajusta la ruta si clonaste el repositorio en otra carpeta.

```powershell
cd 'D:\@unsa\gestor-de-torneos'
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Contraseña MySQL de torneos_app' -AsSecureString)).Password
mvn spring-boot:run
```

Introduce la contraseña de MySQL de `torneos_app`. Cuando aparezca `Started TorneosApplication`, abre [localhost:8083](http://localhost:8083). Si el proyecto sigue ejecutándose en otra terminal, detenlo primero con **Ctrl+C** en esa ventana.

## Ejecutar en Linux

Abre una terminal y ejecuta:

```bash
java -version
mvn -version
git clone --branch pre-development https://github.com/bitskoch/gestor-de-torneos.git
cd gestor-de-torneos
export DB_PASSWORD='TU_CLAVE_MYSQL'
export ORGANIZADOR_USUARIO='organizador'
export ORGANIZADOR_CLAVE='TU_CLAVE_DE_ORGANIZADOR'
mvn spring-boot:run
```

Abra su carpeta, ejecuta `git switch pre-development` y luego `mvn spring-boot:run`.

## Probar la aplicación

Abre [Gestor de Torneos](http://localhost:8083). Inicia sesión como organizador para crear un torneo de tipo **LIGA**. Inscribe hasta ocho equipos, cambia el torneo a **EN_CURSO** y genera los encuentros en **Partidos**. Los visitantes pueden inscribir equipos y consultar los resultados, la tabla y la fase final.

En la liguilla, el sorteo determina el calendario y todos juegan una vez contra cada rival. Una victoria vale tres puntos y un empate vale uno. La clasificación desempata por diferencia de goles y luego por nombre de equipo.

Al completar la liguilla, los cuatro primeros pasan a semifinales. El primero juega contra el cuarto y el segundo contra el tercero. Con dos o tres equipos, los dos primeros pasan directamente a la final. Las semifinales y la final requieren un marcador con ganador. El diagrama público muestra los cruces, resultados y campeón.

## Ejecutar el JAR

Desde la raíz del proyecto, estos comandos funcionan tanto en PowerShell como en Linux:

```bash
mvn clean package
java -jar target/torneos.jar
```

Si el puerto 8083 está ocupado, inicia el JAR con `java -jar target/torneos.jar --server.port=8084` y abre [localhost:8084](http://localhost:8084).

## Estructura
```
src/main/java/com/torneos           (monolito modular: un paquete por modulo / contexto delimitado)
├── torneo/         -> Jose   TorneoApi, TorneoResumen (contrato) | TorneoService, TorneoRepository, controladores | modelo/Torneo
├── equipo/         -> Daysi  EquipoApi (contrato) | EquipoService, EquipoRepository, controladores | modelo/Equipo
├── partido/        -> Alvaro PartidoApi, PartidoResumen, FasePartido, ClasificadorLiguilla (contrato) | FixtureService, PartidoRepository | modelo/Partido
├── clasificacion/  -> Luis   ClasificacionService, TablaPosiciones, TraductorDePartidos (anticorrupcion) | modelo/ResultadoPartido
├── usuario/        -> Luis   UsuarioService, UsuarioRepository, seguridad JWT | modelo/Usuario
└── common/         -> compartido (Home, manejo de errores)
src/main/resources  -> application.properties, db/migration/, templates/
src/test/java       -> pruebas unitarias + ArquitecturaModularTest (ArchUnit)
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

El `Jenkinsfile` ejecuta las pruebas de Maven y, en la etapa **Selenium**, abre Chrome sin interfaz para iniciar sesión como organizador, crear un torneo y comprobar que sigue en la lista al recargar. La prueba inicia la aplicación en un puerto dinámico con una base H2 temporal. Jenkins publica los resultados JUnit y archiva `target/torneos.jar`.

1. En **Manage Jenkins → Tools**, configura un JDK con el nombre `JDK17` y Java 17, y una instalacion Maven con el nombre `Maven3` (Maven 3.9 o posterior).
2. Crea un job **Pipeline** y selecciona **Pipeline script from SCM**.
3. Selecciona **Git**, usa `https://github.com/bitskoch/gestor-de-torneos.git`, configura la rama `development` y deja `Jenkinsfile` como *Script Path*.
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

El [informe ZAP de la aplicación local](output/zap/gestor-torneos-zap.html) documenta las alertas observadas en cinco respuestas GET públicas.


## SonarQube
```powershell
# 1) levantar SonarQube (http://localhost:9000, admin/admin) y crear el proyecto "torneos" + token
mvn clean test
sonar-scanner -Dsonar.token=token        # usa sonar-project.properties
```



## SonarQube y ZAP en el pipeline

Para validar `development`, configura un job **Pipeline script from SCM** con el repositorio de GitHub, el *Branch Specifier* `*/development` y `Jenkinsfile` como ruta del script. Las etapas adicionales se activan desde **Build with Parameters**. En un job nuevo, la primera ejecución carga los parámetros del Jenkinsfile.

| Parámetro | Requisitos del agente Windows | Resultado |
| --- | --- | --- |
| `RUN_SONARQUBE` | `sonar-scanner.bat` en el PATH, SonarQube accesible según `sonar-project.properties` y una credencial de tipo **Secret text** con ID `sonarqube-token` para un token con permiso de análisis. | Envía el análisis y la cobertura JaCoCo al servidor. La etapa espera el Quality Gate y falla si el servidor lo rechaza. |
| `RUN_ZAP` | `zap.bat` en el PATH, Java 17 o superior, complementos Automation Framework, Passive Scanner, Passive Scan Rules y Report Generation, y la aplicación de prueba disponible en `http://localhost:8083`. | Ejecuta cinco consultas GET públicas con el [plan pasivo](qa/zap/pasivo.yaml), espera a que termine el análisis y archiva `target/zap/zap-pasivo.html`. |

Activa ambas opciones para incluir los dos análisis en la misma ejecución. Los resultados y los informes quedan asociados al build de Jenkins.
