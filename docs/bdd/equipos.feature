# language: es
Característica: Gestión de equipos y jugadores

  Escenario: Listar equipos inscritos
    Dado que la API pública está disponible
    Cuando envío GET /api/v1/equipos
    Entonces recibo HTTP 200 y equipos con id, nombre, escuela y torneoId

  Escenario: Inscribir equipo con éxito
    Dado que el torneo está en inscripción y el nombre está disponible
    Cuando envío POST /api/v1/equipos
    Entonces recibo HTTP 201 y el equipo con su id

  Escenario: Rechazar equipo con nombre repetido
    Dado que ya existe un equipo con ese nombre en el torneo
    Cuando envío POST /api/v1/equipos
    Entonces recibo HTTP 400

  Escenario: Agregar jugador con éxito
    Dado que el equipo existe y el dorsal está libre
    Cuando envío POST /api/v1/equipos/{id}/jugadores
    Entonces recibo HTTP 201 y el jugador

  Escenario: Rechazar dorsal fuera de rango
    Dado que el dorsal es 100
    Cuando envío POST /api/v1/equipos/{id}/jugadores
    Entonces recibo HTTP 400

  Escenario: Agregar jugador a un equipo inexistente
    Dado que el ID 0 no pertenece a ningún equipo
    Cuando envío POST /api/v1/equipos/0/jugadores
    Entonces recibo HTTP 404

  Escenario: Buscar equipos por nombre
    Dado que existe un equipo cuyo nombre contiene el fragmento
    Cuando envío GET /api/v1/equipos?q=fragmento
    Entonces recibo HTTP 200 y solo coincidencias
