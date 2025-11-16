-- Actividad 2.7 – Caso integrado completo

-- 1 Crear base de datos
CREATE DATABASE IF NOT EXISTS empresa;
USE empresa;

-- 2️ Crear tabla empleados
CREATE TABLE IF NOT EXISTS empleados (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    salario DECIMAL(10,2)
);

-- Insertar empleados de ejemplo
INSERT INTO empleados (nombre, salario) VALUES
('Ana', 1500.00),
('Luis', 1800.00),
('Marta', 2000.00);

-- 3️ Crear tabla proyectos
CREATE TABLE IF NOT EXISTS proyectos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    presupuesto DECIMAL(10,2)
);

-- Insertar proyectos de ejemplo
INSERT INTO proyectos (nombre, presupuesto) VALUES
('Proyecto A', 10000.00),
('Proyecto B', 20000.00);

-- 4️ Crear tabla asignaciones
CREATE TABLE IF NOT EXISTS asignaciones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_empleado INT,
    id_proyecto INT,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_empleado) REFERENCES empleados(id),
    FOREIGN KEY (id_proyecto) REFERENCES proyectos(id)
);

-- 5️ Crear procedimiento almacenado para asignar empleados a proyectos
DELIMITER $$
CREATE PROCEDURE asignar_empleado(
    IN p_idEmpleado INT,
    IN p_idProyecto INT
)
BEGIN
    INSERT INTO asignaciones(id_empleado, id_proyecto) VALUES (p_idEmpleado, p_idProyecto);
END$$
DELIMITER ;

-- Comprobar que todo está listo
SELECT * FROM empleados;
SELECT * FROM proyectos;
SELECT * FROM asignaciones;
