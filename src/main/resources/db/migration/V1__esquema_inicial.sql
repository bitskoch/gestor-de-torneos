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
  torneo_id INT NOT NULL,
  CONSTRAINT fk_equipo_torneo FOREIGN KEY (torneo_id) REFERENCES torneo(id),
  CONSTRAINT uq_equipo_torneo_id UNIQUE (torneo_id, id)
);
CREATE TABLE jugador (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  dorsal INT NOT NULL,
  equipo_id INT NOT NULL,
  CONSTRAINT fk_jugador_equipo FOREIGN KEY (equipo_id) REFERENCES equipo(id)
);
CREATE TABLE partido (
  id INT AUTO_INCREMENT PRIMARY KEY,
  torneo_id INT NOT NULL,
  local_id INT NOT NULL,
  visitante_id INT NOT NULL,
  goles_local INT,
  goles_visitante INT,
  jornada INT NOT NULL,
  CONSTRAINT fk_partido_local FOREIGN KEY (torneo_id, local_id) REFERENCES equipo(torneo_id, id),
  CONSTRAINT fk_partido_visitante FOREIGN KEY (torneo_id, visitante_id) REFERENCES equipo(torneo_id, id),
  CONSTRAINT chk_partido_equipos_distintos CHECK (local_id <> visitante_id),
  CONSTRAINT chk_partido_marcador CHECK (
    (goles_local IS NULL AND goles_visitante IS NULL)
    OR (goles_local IS NOT NULL AND goles_visitante IS NOT NULL
        AND goles_local BETWEEN 0 AND 30 AND goles_visitante BETWEEN 0 AND 30)
  )
);
CREATE TABLE usuario (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  rol VARCHAR(20) NOT NULL
);
