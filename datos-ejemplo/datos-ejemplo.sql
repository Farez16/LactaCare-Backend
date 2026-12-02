-- Datos de ejemplo FICTICIOS para probar LactaCare en local.
-- Requiere que el backend haya arrancado una vez (Hibernate crea las tablas con ddl-auto=update).
-- Uso: docker exec -i lactacare-mysql mysql -ulactacare -pcambiar-esta-clave lactacare < datos-ejemplo/datos-ejemplo.sql
--
-- Usuarios (contraseña de los tres: Demo1234):
--   paciente@lactacare.test       Paciente
--   medico@lactacare.test         Médico
--   admin@lactacare.test          Administrador

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE ubicacion_contenedor; TRUNCATE contenedores_leche; TRUNCATE atenciones; TRUNCATE reservas;
TRUNCATE sistema_alertas; TRUNCATE estado_refrigerador; TRUNCATE refrigerador; TRUNCATE cubiculos;
TRUNCATE persona_empleado; TRUNCATE personas_pacientes; TRUNCATE lactantes; TRUNCATE contactos_emergencia;
TRUNCATE sala_lactancia; TRUNCATE horarios_sala; TRUNCATE dias_laborables_sala;
TRUNCATE horarios_empleado; TRUNCATE dias_laborables_empleado; TRUNCATE institucion; TRUNCATE roles;
TRUNCATE sistema_sugerencias; TRUNCATE sistema;
SET FOREIGN_KEY_CHECKS = 1;

-- BCrypt de "Demo1234"
SET @clave = '$2a$10$W5MtTfTVMPo/oz.ANzqm2uMY6qQ0ubNNwsOyD9OIvcYVLB.klbZXK';

INSERT INTO roles (id_roles, nombre_rol) VALUES (1, 'ADMINISTRADOR'), (2, 'MEDICO');

INSERT INTO sistema (id_sistema, nombre_sistema, eslogan, logo_sistema)
VALUES (1, 'LactaCare', 'Equilibrando trabajo, estudios y maternidad', NULL);

INSERT INTO institucion (id_institucion, nombre_institucion, logo_institucion)
VALUES (1, 'Universidad de Ejemplo', NULL), (2, 'Hospital de Ejemplo', NULL);

INSERT INTO horarios_sala (id_horario_sala, hora_apertura, hora_cierre, hora_inicio_descanso, hora_fin_descanso)
VALUES (1, '07:00', '19:00', '12:00', '13:00'), (2, '08:00', '17:00', '12:30', '13:30');

INSERT INTO dias_laborables_sala (id_dia_laborable_sala, dia_lunes, dia_martes, dia_miercoles, dia_jueves, dia_viernes, dia_sabado, dia_domingo)
VALUES (1, 1, 1, 1, 1, 1, 0, 0), (2, 1, 1, 1, 1, 1, 1, 0);

INSERT INTO sala_lactancia (id_lactario, nombre_cmedico, direccion_cmedico, correo_cmedico, telefono_cmedico,
                            latitud_cmedico, longitud_cmedico, estado, id_horario_sala, id_dia_laborable_sala, id_institucion)
VALUES (1, 'Lactario Campus Central', 'Av. Ficticia 123 y Calle Ejemplo', 'lactario.central@lactacare.test', '072000001',
        '-2.9001', '-79.0059', 'ACTIVO', 1, 1, 1),
       (2, 'Lactario Hospital Norte', 'Calle Imaginaria 45', 'lactario.norte@lactacare.test', '072000002',
        '-2.8890', '-78.9930', 'ACTIVO', 2, 2, 2);

INSERT INTO cubiculos (id, nombre_cubiculo, estado_cubiculo, id_sala_lactancia) VALUES
 (1, 'Cubículo 1', 'DISPONIBLE', 1), (2, 'Cubículo 2', 'DISPONIBLE', 1), (3, 'Cubículo 3', 'DISPONIBLE', 1),
 (4, 'Cubículo A', 'DISPONIBLE', 2), (5, 'Cubículo B', 'DISPONIBLE', 2);

INSERT INTO refrigerador (id_refrigerador, capacidad_max_refri, piso_refrigerador, fila_regrigerador, columna_refrigerador, id_lactario)
VALUES (1, 36, 3, 3, 4, 1), (2, 24, 2, 3, 4, 2);

INSERT INTO horarios_empleado (id_horario_empleado, hora_inicio_jornada, hora_fin_jornada, hora_inicio_descanso, hora_fin_descanso)
VALUES (1, '07:00', '15:00', '12:00', '13:00');

INSERT INTO dias_laborables_empleado (id_dia_laborable_empleado, dia_lunes, dia_martes, dia_miercoles, dia_jueves, dia_viernes, dia_sabado, dia_domingo)
VALUES (1, 1, 1, 1, 1, 1, 0, 0);

INSERT INTO persona_empleado (id_per_empleado, cedula, primer_nombre, segundo_nombre, primer_apellido, segundo_apellido,
                              correo, telefono, fechanacimiento, password, auth_provider, account_status, estado,
                              profile_completed, require_password_change, rol_empleado, id_sala_lactancia,
                              id_horario_empleado, id_dia_laborable_empleado)
VALUES (1, '0100000025', 'Carlos', NULL, 'Admin', 'Ejemplo', 'admin@lactacare.test', '0990000002', '1988-02-20',
        @clave, 'LOCAL', 'ACTIVE', 'ACTIVO', 1, 0, 1, NULL, NULL, NULL),
       (2, '0100000033', 'Laura', NULL, 'Médica', 'Ejemplo', 'medico@lactacare.test', '0990000003', '1990-07-08',
        @clave, 'LOCAL', 'ACTIVE', 'ACTIVO', 1, 0, 2, 1, 1, 1);

INSERT INTO personas_pacientes (id, cedula, primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, correo,
                                telefono, fecha_nacimiento, discapacidad, password, auth_provider, account_status,
                                profile_completed, id_sala_lactancia)
VALUES (1, '0100000017', 'Ana', 'Lucía', 'Prueba', 'Ejemplo', 'paciente@lactacare.test', '0990000001', '1996-04-12',
        0, @clave, 'LOCAL', 'ACTIVE', 1, 1),
       (2, '0100000041', 'Sofía', NULL, 'Demo', 'Ficticia', 'paciente2@lactacare.test', '0990000004', '1994-11-30',
        0, @clave, 'LOCAL', 'ACTIVE', 1, 1);

INSERT INTO lactantes (id, nombre, fecha_nacimiento, genero, id_persona_paciente)
VALUES (1, 'Mateo', DATE_SUB(CURDATE(), INTERVAL 5 MONTH), 'M', 1);

-- Reservas: hoy y mañana ('EN RESERVA', el estado que usa el flujo móvil) y días anteriores (finalizadas)
INSERT INTO reservas (id, estado, fecha, hora_inicio, hora_fin, id_cubiculo, id_persona_paciente, id_sala_lactancia) VALUES
 (1, 'EN RESERVA', CURDATE(),                            '10:00', '10:30', 1, 1, 1),
 (2, 'EN RESERVA', CURDATE(),                            '11:00', '11:30', 2, 2, 1),
 (3, 'EN RESERVA', DATE_ADD(CURDATE(), INTERVAL 1 DAY),  '09:00', '09:30', 1, 1, 1),
 (4, 'FINALIZADO', DATE_SUB(CURDATE(), INTERVAL 1 DAY),  '09:00', '09:30', 1, 1, 1),
 (5, 'FINALIZADO', DATE_SUB(CURDATE(), INTERVAL 3 DAY),  '14:00', '14:30', 3, 1, 1),
 (6, 'FINALIZADO', DATE_SUB(CURDATE(), INTERVAL 2 DAY),  '08:30', '09:00', 2, 2, 1);

INSERT INTO atenciones (id, fecha, hora, id_reserva, id_persona_empleado) VALUES
 (1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), '09:05', 4, 2),
 (2, DATE_SUB(CURDATE(), INTERVAL 3 DAY), '14:05', 5, 2),
 (3, DATE_SUB(CURDATE(), INTERVAL 2 DAY), '08:35', 6, 2);

INSERT INTO contenedores_leche (id, cantidad_mililitros, estado, fecha_hora_extraccion, fecha_hora_caducidad, id_atencion) VALUES
 (1, 120.00, 'REFRIGERADA', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '09:15'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 3 DAY), '09:15'), 1),
 (2,  90.00, 'REFRIGERADA', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '09:20'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 3 DAY), '09:20'), 1),
 (3, 150.00, 'POR RETIRAR', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '14:15'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '14:15'), 2),
 (4, 110.00, 'REFRIGERADA', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '08:45'), TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 2 DAY), '08:45'), 3);

INSERT INTO ubicacion_contenedor (id_ubicacion, piso_refrigerador, fila_refrigerador, columna_refrigerador, id_contenedor, id_refrigerador) VALUES
 (1, 1, 1, 1, 1, 1), (2, 1, 1, 2, 2, 1), (3, 2, 1, 1, 3, 1), (4, 1, 2, 1, 4, 1);

INSERT INTO estado_refrigerador (id_est_refrigerador, fecha_actividad_est_refrigerador, hora_actividad_est_refrigerador,
                                 temperatura_est_refrigerador, humedad_est_refrigerador, id_refrigerador)
VALUES (1, CURDATE(), '08:00', 4.10, 45.00, 1), (2, CURDATE(), '12:00', 4.30, 46.00, 1);

INSERT INTO sistema_alertas (id, fecha_hora_alerta, numero_iot, temperatura_alerta, tipo_alerta, id_refrigerador) VALUES
 (1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '03:12'), 'IOT01', 8.4, 'ALTA', 1),
 (2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '22:40'), 'IOT02', 1.1, 'BAJA', 2);

INSERT INTO sistema_sugerencias (id_sugerencias, titulo_sugerencias, `detalle sugerencias`, tipo_sugerencia, estado, link_imagen) VALUES
 (1, 'Hidratación', 'Bebe agua antes y después de cada extracción.', 'TIP', 'ACTIVO', NULL),
 (2, 'Conservación', 'La leche refrigerada se conserva hasta 4 días entre 0 °C y 4 °C.', 'TIP', 'ACTIVO', NULL),
 (3, 'Rutina', 'Extraer leche a horas regulares ayuda a mantener la producción.', 'TIP', 'ACTIVO', NULL);
