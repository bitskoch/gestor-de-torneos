# language: es
Característica: Calendario y resultados

  Escenario: Poner el torneo en curso
    Dado que soy organizador y el torneo tiene 2 equipos
    Cuando envío POST /api/v1/torneos/{id}/estado con EN_CURSO
    Entonces recibo HTTP 200 y el estado EN_CURSO

  Escenario: Rechazar la generación del fixture sin token
    Dado que no envío token
    Cuando envío POST /api/v1/torneos/{id}/partidos/generar
    Entonces recibo HTTP 401

  Escenario: Generar el fixture
    Dado que soy organizador y el torneo está EN_CURSO
    Cuando envío POST /api/v1/torneos/{id}/partidos/generar
    Entonces recibo HTTP 200 y la cantidad de partidos

  Escenario: Listar los partidos del torneo
    Dado que el fixture fue generado
    Cuando envío GET /api/v1/torneos/{id}/partidos
    Entonces recibo HTTP 200 y los partidos con su fase

  Escenario: Rechazar un marcador negativo
    Dado que envío goles negativos
    Cuando envío POST .../resultado
    Entonces recibo HTTP 400

  Escenario: Registrar el resultado de un partido
    Dado que soy organizador y el partido está pendiente
    Cuando envío POST .../resultado con 2 - 1
    Entonces recibo HTTP 200 y el marcador
