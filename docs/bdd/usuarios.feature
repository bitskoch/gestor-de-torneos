# language: es
Característica: Autenticación JWT sin estado

  Escenario: Iniciar sesión con credenciales válidas
    Dado que soy un organizador registrado
    Cuando envío POST /api/v1/auth/login con usuario y clave
    Entonces recibo HTTP 200 y un token JWT de tipo Bearer

  Escenario: Rechazar credenciales inválidas
    Dado que envío una clave incorrecta
    Cuando envío POST /api/v1/auth/login
    Entonces recibo HTTP 401 y ningún token

  Escenario: Rechazar una operación de organizador sin token
    Dado que no envío el encabezado Authorization
    Cuando envío POST /api/v1/torneos
    Entonces recibo HTTP 401
