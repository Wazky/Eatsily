-- EATSILY: personas y usuarios de ejemplo.
-- Todos los usuarios tienen la contraseña "eatsily123" (hash BCrypt real, 10 rondas,
-- igual que BCrypt.gensalt() en el registro). La app tiene un único rol: USER.
-- pedromd está bloqueado a propósito, para enseñar el bloqueo de cuentas.

SET NAMES utf8mb4;

USE `eatsily`;

INSERT INTO `people` (`id_person`, `name`, `surname`) VALUES
(1,  'Juan',   'Pérez García'),
(2,  'María',  'López Martínez'),
(3,  'Carlos', 'Rodríguez Fernández'),
(4,  'Ana',    'Gómez Sánchez'),
(5,  'Pedro',  'Martín Díaz'),
(6,  'Laura',  'Hernández Ruiz'),
(7,  'Miguel', 'Jiménez Castro'),
(8,  'Elena',  'Torres Ortega'),
(9,  'David',  'Navarro Ramos'),
(10, 'Sofía',  'Romero Molina');

INSERT INTO `users` (`id_user`, `username`, `password_hash`, `email`, `role`, `active`, `blocked`, `failed_login_attempts`, `creation_date`, `preferred_locale`, `person_id`) VALUES
(1,  'juanpg',   '$2a$10$T8MqrAwjXuU34SwYBfsnFOnE7sQ/Lu/Sz6yp7/fnjwEC4.XAQMlk.', 'juan.perez@example.com',       'USER', TRUE, FALSE, 0, '2026-01-12 10:15:00', NULL, 1),
(2,  'marialm',  '$2a$10$T8MqrAwjXuU34SwYBfsnFOnE7sQ/Lu/Sz6yp7/fnjwEC4.XAQMlk.', 'maria.lopez@example.com',      'USER', TRUE, FALSE, 0, '2026-01-20 18:40:00', 'es', 2),
(3,  'carlosrf', '$2a$10$T8MqrAwjXuU34SwYBfsnFOnE7sQ/Lu/Sz6yp7/fnjwEC4.XAQMlk.', 'carlos.rodriguez@example.com', 'USER', TRUE, FALSE, 0, '2026-02-03 09:05:00', NULL, 3),
(4,  'anags',    '$2a$10$T8MqrAwjXuU34SwYBfsnFOnE7sQ/Lu/Sz6yp7/fnjwEC4.XAQMlk.', 'ana.gomez@example.com',        'USER', TRUE, FALSE, 0, '2026-02-17 21:30:00', 'en', 4),
(5,  'pedromd',  '$2a$10$T8MqrAwjXuU34SwYBfsnFOnE7sQ/Lu/Sz6yp7/fnjwEC4.XAQMlk.', 'pedro.martin@example.com',     'USER', TRUE, TRUE,  5, '2026-03-02 12:00:00', NULL, 5),
(6,  'laurahr',  '$2a$10$T8MqrAwjXuU34SwYBfsnFOnE7sQ/Lu/Sz6yp7/fnjwEC4.XAQMlk.', 'laura.hernandez@example.com',  'USER', TRUE, FALSE, 0, '2026-03-25 17:20:00', 'gl', 6),
(7,  'migueljc', '$2a$10$T8MqrAwjXuU34SwYBfsnFOnE7sQ/Lu/Sz6yp7/fnjwEC4.XAQMlk.', 'miguel.jimenez@example.com',   'USER', TRUE, FALSE, 0, '2026-04-08 08:45:00', NULL, 7),
(8,  'elenato',  '$2a$10$T8MqrAwjXuU34SwYBfsnFOnE7sQ/Lu/Sz6yp7/fnjwEC4.XAQMlk.', 'elena.torres@example.com',     'USER', TRUE, FALSE, 0, '2026-05-14 19:10:00', 'gl', 8),
(9,  'davidnr',  '$2a$10$T8MqrAwjXuU34SwYBfsnFOnE7sQ/Lu/Sz6yp7/fnjwEC4.XAQMlk.', 'david.navarro@example.com',    'USER', TRUE, FALSE, 0, '2026-06-01 13:25:00', NULL, 9),
(10, 'sofiar',   '$2a$10$T8MqrAwjXuU34SwYBfsnFOnE7sQ/Lu/Sz6yp7/fnjwEC4.XAQMlk.', 'sofia.romero@example.com',     'USER', TRUE, FALSE, 0, '2026-06-22 10:00:00', 'es', 10);
