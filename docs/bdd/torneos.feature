# language: es
Característica: Gestión de torneos

  Escenario: Listar torneos
    Dado que la API pública está disponible
    Cuando envío GET /api/v1/torneos
    Entonces recibo HTTP 200 y un arreglo con id, nombre, tipo, estado y maxEquipos

  Escenario: Crear torneo con éxito
    Dado que soy un organizador autenticado y los datos son válidos
    Cuando envío POST /api/v1/torneos
    Entonces recibo HTTP 201, el id generado y la cabecera Location

  Escenario: Crear torneo con cupo inválido
    Dado que el cupo es 9 y el máximo es 8
    Cuando envío POST /api/v1/torneos
    Entonces recibo HTTP 400 con un mensaje sobre el cupo

  Escenario: Consultar el resumen de un torneo
    Dado que torneoId identifica un torneo existente
    Cuando envío GET /api/v1/torneos/{torneoId}/resumen
    Entonces recibo HTTP 200 con el resumen
