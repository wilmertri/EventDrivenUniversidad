-- Datos de prueba para demo Event-Driven Architecture
-- Se ejecuta automáticamente al arrancar gracias a spring.sql.init.mode=always

-- Estudiantes
INSERT INTO estudiantes (nombre, email, codigo)
VALUES ('Juan Pérez',    'juan.perez@universidad.edu.co',    'EST001');

INSERT INTO estudiantes (nombre, email, codigo)
VALUES ('María López',   'maria.lopez@universidad.edu.co',   'EST002');

INSERT INTO estudiantes (nombre, email, codigo)
VALUES ('Carlos García', 'carlos.garcia@universidad.edu.co', 'EST003');

-- Materias
INSERT INTO materias (nombre, creditos, codigo)
VALUES ('Programación Orientada a Objetos', 3, 'MAT001');

INSERT INTO materias (nombre, creditos, codigo)
VALUES ('Arquitectura de Software',         3, 'MAT002');
