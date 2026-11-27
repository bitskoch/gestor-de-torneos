CREATE TABLE torneo (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  tipo VARCHAR(20) NOT NULL,
  estado VARCHAR(20) NOT NULL,
  max_equipos INT NOT NULL
);
CREATE TABLE equipo (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  ciudad VARCHAR(100) NOT NULL,
  torneo_id INT NOT NULL
);
CREATE TABLE jugador (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  dorsal INT NOT NULL,
  equipo_id INT NOT NULL
);
CREATE TABLE partido (
  id INT AUTO_INCREMENT PRIMARY KEY,
  torneo_id INT NOT NULL,
  local_id INT NOT NULL,
  visitante_id INT NOT NULL,
  goles_local INT,
  goles_visitante INT,
  jornada INT NOT NULL
);
CREATE TABLE usuario (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(100) NOT NULL,
  rol VARCHAR(20) NOT NULL
);
