# language: es
Característica: Consulta pública de equipos
  Como visitante quiero consultar equipos inscritos por nombre o ver el listado completo.

  Escenario: Listar equipos inscritos
    Dado que la API pública está disponible
    Cuando envío GET "/api/v1/equipos"
    Entonces recibo HTTP 200 y un arreglo JSON
    Y cada equipo incluye id, nombre, escuela y torneoId

  Escenario: Buscar equipos por nombre
    Dado que existe un equipo cuyo nombre contiene el fragmento configurado en busqueda
    Cuando envío GET "/api/v1/equipos" con el parámetro "q" igual a busqueda
    Entonces recibo HTTP 200 y al menos una coincidencia en JSON
    Y todos los nombres devueltos contienen el fragmento sin distinguir mayúsculas

