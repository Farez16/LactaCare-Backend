-- Script SQL para aumentar tamaño de columna imagen_perfil
-- Ejecutar en MySQL/MariaDB

-- Cambiar tipo de columna a LONGTEXT para soportar imágenes Base64
ALTER TABLE personas_pacientes 
MODIFY COLUMN imagen_perfil LONGTEXT;

-- Verificar el cambio
DESCRIBE personas_pacientes;
