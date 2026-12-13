# language: es
Característica: Tabla de posiciones

  Escenario: Consultar la tabla de posiciones
    Dado que el único partido de la liguilla terminó 2 - 1
    Cuando envío GET /api/v1/torneos/{id}/clasificacion
    Entonces recibo HTTP 200, el ganador con 3 puntos y la final generada

  Escenario: Consultar la clasificación de un torneo sin partidos
    Dado que consulto un torneo sin partidos jugados
    Cuando envío GET /api/v1/torneos/{id}/clasificacion
    Entonces recibo HTTP 200 con tabla y semifinales
