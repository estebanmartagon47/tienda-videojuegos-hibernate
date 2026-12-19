-- Práctica Tema 3 (Acceso a Datos): Hibernate - Tienda de videojuegos
-- Script de creación de la base de datos, la tabla y el usuario de la aplicación

-- 1) Base de datos
CREATE DATABASE IF NOT EXISTS tienda_videojuegos
  CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish2_ci;
USE tienda_videojuegos;

-- 2) Tabla compatible con la clase Videojuegos
CREATE TABLE IF NOT EXISTS videojuegos (
  idVideojuego INT NOT NULL AUTO_INCREMENT,
  titulo       VARCHAR(100) NOT NULL,
  plataforma   VARCHAR(50)  NOT NULL,
  precio       DOUBLE       NOT NULL,
  PRIMARY KEY (idVideojuego)
);

-- 3) Usuario que usará Hibernate para conectarse
CREATE USER IF NOT EXISTS 'hibernateUser'@'localhost' IDENTIFIED BY 'Studium2025#';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER
  ON tienda_videojuegos.* TO 'hibernateUser'@'localhost';
FLUSH PRIVILEGES;
