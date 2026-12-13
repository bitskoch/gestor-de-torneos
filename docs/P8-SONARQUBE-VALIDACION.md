# Validación del rediseño con SonarQube

Proyecto analizado: `gestor-de-torneos`. Ejecución del escáner del 13 de diciembre de 2026 a las 14:02 (hora de Lima), registrada en `.scannerwork/report-task.txt`. El análisis se realizó sobre el árbol local del rediseño antes de preparar los commits.

| Indicador | Resultado en Overall Code |
| --- | --- |
| Quality Gate | Passed |
| Seguridad | 1 hallazgo abierto, calificación D |
| Fiabilidad | 3 hallazgos abiertos, calificación D |
| Mantenibilidad | 9 hallazgos abiertos, calificación A |
| Cobertura | 82,6 % sobre 671 líneas por cubrir |
| Duplicación | 0,8 % sobre aproximadamente 2.100 líneas |

`mvn clean test` aprobó 61 pruebas, incluidas 17 reglas de arquitectura de ArchUnit.

Estos datos reproducen el resumen del panel. La ejecución mostró advertencias y queda pendiente revisar el detalle autenticado de los hallazgos antes de atribuir correcciones a reglas concretas. Los reportes JSON anteriores se conservan como referencias históricas.

Seguimiento en GitHub: #5 y #32.
