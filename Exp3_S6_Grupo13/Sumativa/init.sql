
CREATE DATABASE IF NOT EXISTS Cine_DB;


USE Cine_DB;


CREATE TABLE IF NOT EXISTS Cartelera (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    director VARCHAR(50) NOT NULL,
    anio INT NOT NULL,
    duracion INT NOT NULL COMMENT 'Duracion en minutos',
    genero ENUM('Comedia', 'Drama', 'Accion', 'Terror', 'Ciencia Ficcion', 'Romance', 'Aventura', 'Suspenso') NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    

);

