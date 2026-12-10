# language: es
Característica: Consulta pública de jugadores
  Como visitante quiero consultar el plantel de un equipo y sus números de camiseta.

  Escenario: Listar jugadores de un equipo existente
    Dado que equipoId identifica un equipo existente
    Cuando envío GET "/api/v1/equipos/{equipoId}/jugadores"
    Entonces recibo HTTP 200 y un arreglo JSON
    Y cada jugador pertenece al equipo consultado y tiene un dorsal entero entre 1 y 99
    Y el arreglo está vacío si el equipo todavía no tiene jugadores

  Escenario: Consultar jugadores de un equipo inexistente
    Dado que el ID 0 no pertenece a ningún equipo
    Cuando envío GET "/api/v1/equipos/0/jugadores"
    Entonces recibo HTTP 404
