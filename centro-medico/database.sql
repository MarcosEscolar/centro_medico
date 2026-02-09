-- ============================================================
-- Script de Creación de Base de Datos - CORREGIDO (hash unificado)
-- Sistema de Gestión de Centro Médico
-- SGBD: MySQL
-- ============================================================

-- Crear base de datos
DROP DATABASE IF EXISTS centro_medico;
CREATE DATABASE centro_medico CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE centro_medico;

-- ============================================================
-- TABLA: usuarios
-- ============================================================
CREATE TABLE usuarios (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          username VARCHAR(50) NOT NULL UNIQUE,
                          email VARCHAR(100) NOT NULL UNIQUE,
                          password_hash VARCHAR(255) NOT NULL,
                          nombre VARCHAR(100) NOT NULL,
                          rol ENUM('ADMIN', 'MEDICO', 'RECEPCION') NOT NULL,
                          activo BOOLEAN DEFAULT TRUE,
                          fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          INDEX idx_username (username),
                          INDEX idx_rol (rol)
) ENGINE=InnoDB;

-- ============================================================
-- TABLA: pacientes
-- ============================================================
CREATE TABLE pacientes (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           nombre VARCHAR(100) NOT NULL,
                           apellidos VARCHAR(100) NOT NULL,
                           dni VARCHAR(15) NOT NULL UNIQUE,
                           telefono VARCHAR(20),
                           fecha_nacimiento DATE,
                           historial TEXT,
                           medico_id BIGINT,
                           activo BOOLEAN DEFAULT TRUE,
                           fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           CONSTRAINT fk_paciente_medico FOREIGN KEY (medico_id)
                               REFERENCES usuarios(id) ON DELETE SET NULL,
                           INDEX idx_dni (dni),
                           INDEX idx_medico_id (medico_id)
) ENGINE=InnoDB;

-- ============================================================
-- DATOS DE PRUEBA
-- ============================================================

-- Hash BCrypt a usar para TODOS los usuarios:
-- $2a$10$dEUsG24vk3CkKBZDcO/SIepnN3THB73Zfy8HZ4iIVckiO7gBWBuBe

-- 1 ADMIN
INSERT INTO usuarios (username, email, password_hash, nombre, rol, activo) VALUES
    ('admin', 'admin@centromedico.com', '$2a$10$dEUsG24vk3CkKBZDcO/SIepnN3THB73Zfy8HZ4iIVckiO7gBWBuBe', 'Administrador Sistema', 'ADMIN', TRUE);

-- 2 MEDICOS
INSERT INTO usuarios (username, email, password_hash, nombre, rol, activo) VALUES
                                                                               ('dr.garcia', 'garcia@centromedico.com', '$2a$10$dEUsG24vk3CkKBZDcO/SIepnN3THB73Zfy8HZ4iIVckiO7gBWBuBe', 'Dr. Juan García López', 'MEDICO', TRUE),
                                                                               ('dra.martinez', 'martinez@centromedico.com', '$2a$10$dEUsG24vk3CkKBZDcO/SIepnN3THB73Zfy8HZ4iIVckiO7gBWBuBe', 'Dra. María Martínez Ruiz', 'MEDICO', TRUE);

-- 1 RECEPCION
INSERT INTO usuarios (username, email, password_hash, nombre, rol, activo) VALUES
    ('recepcion', 'recepcion@centromedico.com', '$2a$10$dEUsG24vk3CkKBZDcO/SIepnN3THB73Zfy8HZ4iIVckiO7gBWBuBe', 'Personal Recepción', 'RECEPCION', TRUE);

-- Pacientes (2 asignados a cada médico)
-- Pacientes del Dr. García (ID: 2)
INSERT INTO pacientes (nombre, apellidos, dni, telefono, fecha_nacimiento, historial, medico_id, activo) VALUES
                                                                                                             ('Carlos', 'Fernández Sánchez', '12345678A', '666111222', '1980-05-15', 'Hipertensión arterial. Control periódico. Última revisión: normal.', 2, TRUE),
                                                                                                             ('Ana', 'López Hernández', '23456789B', '666222333', '1992-08-23', 'Alergia a penicilina. Asma leve controlada con inhalador.', 2, TRUE);

-- Pacientes de la Dra. Martínez (ID: 3)
INSERT INTO pacientes (nombre, apellidos, dni, telefono, fecha_nacimiento, historial, medico_id, activo) VALUES
                                                                                                             ('Pedro', 'González Díaz', '34567890C', '666333444', '1975-12-10', 'Diabetes tipo 2. Tratamiento con metformina. Buen control glucémico.', 3, TRUE),
                                                                                                             ('Laura', 'Ruiz Moreno', '45678901D', '666444555', '1988-03-28', 'Migraña crónica. Tratamiento preventivo. Reducción de episodios.', 3, TRUE);

-- ============================================================
-- VERIFICACIÓN
-- ============================================================

-- Mostrar usuarios creados
SELECT id, username, nombre, rol, activo FROM usuarios;

-- Mostrar pacientes con su médico asignado
SELECT
    p.id,
    p.nombre,
    p.apellidos,
    p.dni,
    u.nombre AS medico_asignado
FROM pacientes p
         LEFT JOIN usuarios u ON p.medico_id = u.id;

-- ============================================================
-- NOTAS IMPORTANTES:
-- ============================================================
-- TODOS LOS USUARIOS EN ESTE SCRIPT USAN EL MISMO HASH BCrypt indicado arriba.
-- Si ya tienes la base de datos creada y quieres actualizar todas las contraseñas
-- para que usen este hash, ejecuta la sentencia UPDATE siguiente:
--
-- UPDATE usuarios
-- SET password_hash = '$2a$10$dEUsG24vk3CkKBZDcO/SIepnN3THB73Zfy8HZ4iIVckiO7gBWBuBe';
--
-- ============================================================

SELECT username,
       password_hash,
       CHAR_LENGTH(password_hash) AS char_len,
       LENGTH(password_hash) AS byte_len,
       HEX(password_hash) AS hex
FROM usuarios
WHERE username = 'admin';

SELECT username, activo FROM usuarios WHERE username='admin';
-- safe mode
SET SQL_SAFE_UPDATES = 0;