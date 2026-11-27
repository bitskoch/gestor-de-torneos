INSERT INTO torneo (nombre, tipo, estado, max_equipos) VALUES ('Copa Verano', 'LIGA', 'INSCRIPCION', 8);
INSERT INTO torneo (nombre, tipo, estado, max_equipos) VALUES ('Copa Eliminatoria', 'ELIMINATORIA', 'INSCRIPCION', 8);
INSERT INTO equipo (nombre, ciudad, torneo_id) VALUES ('Alianza', 'Lima', 1);
INSERT INTO equipo (nombre, ciudad, torneo_id) VALUES ('Cienciano', 'Cusco', 1);
INSERT INTO equipo (nombre, ciudad, torneo_id) VALUES ('Melgar', 'Arequipa', 1);
INSERT INTO equipo (nombre, ciudad, torneo_id) VALUES ('Alianza Atletico', 'Sullana', 1);
INSERT INTO jugador (nombre, dorsal, equipo_id) VALUES ('Juan Perez', 10, 1);
INSERT INTO usuario (username, password, rol) VALUES ('admin', 'admin123', 'ADMIN');
INSERT INTO usuario (username, password, rol) VALUES ('jose', '1234', 'ORGANIZADOR');
