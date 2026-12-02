-- EATSILY: bibliotecas de ejemplo.
-- Nombre y descripción son texto libre del usuario (sin traducciones).
-- icon/color son claves de LibraryAppearance.java.
-- Las bibliotecas 1 y 11 contienen una receta privada de otro usuario: solo la ve su
-- autor (regla de visibilidad aplicada en SQL, LibraryRecipeDAO.VISIBLE_TO_VIEWER).

SET NAMES utf8mb4;

USE `eatsily`;

INSERT INTO `libraries` (`id_library`, `user_id`, `name`, `description`, `icon`, `color`, `is_public`, `created_at`, `updated_at`) VALUES
(1, 1, 'Cenas rápidas de diario', 'Recetas de menos de media hora para entre semana.', 'clock', 'accent', TRUE, '2026-03-01 21:00:00', '2026-03-01 21:00:00'),
(2, 1, 'Para el táper', NULL, 'basket', 'green', FALSE, '2026-03-02 08:30:00', '2026-03-02 08:30:00'),
(3, 2, 'Cocina gallega', 'Lo mejor de la cocina de Galicia: del polbo á feira a las filloas.', 'heart', 'red', TRUE, '2026-04-10 19:00:00', '2026-04-10 19:00:00'),
(4, 3, 'Lo que como en el trabajo', 'Comidas que aguantan bien en la mochila.', 'basket', 'blue', TRUE, '2026-03-10 13:00:00', '2026-03-10 13:00:00'),
(5, 4, 'Weekend baking', 'Sweet things for slow Sundays.', 'gift', 'orange', TRUE, '2026-07-20 16:00:00', '2026-07-20 16:00:00'),
(6, 4, 'Asian night', NULL, 'fire', 'red', FALSE, '2026-03-16 20:00:00', '2026-03-16 20:00:00'),
(7, 6, 'Receitas da avoa', 'As receitas de sempre, coma as da casa.', 'heart', 'secondary', TRUE, '2026-04-06 12:00:00', '2026-04-06 12:00:00'),
(8, 7, 'Batch cooking del domingo', 'Lo que cocino el domingo para toda la semana.', 'calendar', 'primary', TRUE, '2026-05-03 10:00:00', '2026-05-03 10:00:00'),
(9, 8, 'Mariscadas', 'Polbo, mexillóns e todo o que vén do mar.', 'star', 'blue', TRUE, '2026-05-21 20:00:00', '2026-05-21 20:00:00'),
(10, 10, 'Postres', 'Mis dulces favoritos.', 'cup', 'accent', FALSE, '2026-07-02 18:00:00', '2026-07-02 18:00:00'),
(11, 9, 'Verano', 'Platos fríos y ligeros para cuando aprieta el calor.', 'sun', 'orange', TRUE, '2026-06-09 13:00:00', '2026-06-09 13:00:00'),
(12, 10, 'Para cuando hace frío', 'Cuchara y horno para el invierno.', 'snow', 'gray', TRUE, '2026-09-20 19:00:00', '2026-09-20 19:00:00'),
(13, 1, 'Por probar', NULL, 'bookmark', 'gray', FALSE, '2026-11-21 22:00:00', '2026-11-21 22:00:00');

INSERT INTO `library_recipes` (`library_id`, `recipe_id`, `added_at`) VALUES
(1, 9, '2026-03-02 00:17:00.250'),  -- Espaguetis a la carbonara
(1, 13, '2026-04-22 23:47:00.250'),  -- Salmón al horno con espárragos
(1, 22, '2026-10-11 23:27:00.250'),  -- Tofu and vegetable stir-fry
(1, 29, '2026-11-14 12:47:00.250'),  -- Ensalada de garbanzos para llevar
(1, 27, '2026-11-14 16:04:00.500'),  -- Homemade ramen (work in progress) (privada ajena: B1)
(2, 4, '2026-03-02 11:47:00.250'),  -- Lentejas estofadas con chorizo
(2, 3, '2026-05-20 21:32:00.250'),  -- Empanada de atún
(2, 12, '2026-06-08 14:02:00.250'),  -- Hummus casero
(2, 29, '2026-11-14 12:47:00.250'),  -- Ensalada de garbanzos para llevar
(3, 2, '2026-04-10 22:17:00.250'),  -- Polbo á feira
(3, 3, '2026-05-20 21:32:00.250'),  -- Empanada de atún
(3, 14, '2026-08-03 19:47:00.250'),  -- Arroz con leite
(3, 18, '2026-09-18 16:32:00.250'),  -- Caldo galego
(3, 19, '2026-09-25 20:47:00.250'),  -- Torta de Santiago
(3, 28, '2026-11-08 20:17:00.250'),  -- Filloas
(3, 30, '2026-11-20 23:17:00.250'),  -- Mexillóns á mariñeira
(4, 5, '2026-03-10 16:17:00.250'),  -- Ensalada César completa
(4, 24, '2026-10-19 11:17:00.250'),  -- Mi bocadillo de los lunes
(4, 29, '2026-11-14 12:47:00.250'),  -- Ensalada de garbanzos para llevar
(5, 11, '2026-07-20 19:17:00.250'),  -- Galletas de avena y chocolate
(5, 19, '2026-09-25 20:47:00.250'),  -- Torta de Santiago
(5, 21, '2026-10-06 21:37:00.250'),  -- Bizcocho de yogur
(5, 25, '2026-10-24 21:02:00.250'),  -- Chocolate walnut brownie
(6, 6, '2026-03-16 23:17:00.250'),  -- Prawn pad thai
(6, 22, '2026-10-11 23:27:00.250'),  -- Tofu and vegetable stir-fry
(7, 14, '2026-08-03 19:47:00.250'),  -- Arroz con leite
(7, 18, '2026-09-18 16:32:00.250'),  -- Caldo galego
(7, 19, '2026-09-25 20:47:00.250'),  -- Torta de Santiago
(7, 28, '2026-11-08 20:17:00.250'),  -- Filloas
(8, 4, '2026-05-03 13:17:00.250'),  -- Lentejas estofadas con chorizo
(8, 7, '2026-07-01 14:37:00.250'),  -- Crema de calabaza
(8, 10, '2026-07-01 17:54:00.500'),  -- Pollo al curry con arroz
(8, 18, '2026-09-18 16:32:00.250'),  -- Caldo galego
(8, 23, '2026-10-15 15:47:00.250'),  -- Gazpacho andaluz
(9, 2, '2026-05-21 23:17:00.250'),  -- Polbo á feira
(9, 8, '2026-06-15 00:17:00.250'),  -- Merluza en salsa verde con almejas
(9, 20, '2026-10-01 17:17:00.250'),  -- Paella de marisco
(9, 30, '2026-11-20 23:17:00.250'),  -- Mexillóns á mariñeira
(10, 11, '2026-07-18 20:17:00.250'),  -- Galletas de avena y chocolate
(10, 14, '2026-08-03 19:47:00.250'),  -- Arroz con leite
(10, 19, '2026-09-25 20:47:00.250'),  -- Torta de Santiago
(10, 21, '2026-10-06 21:37:00.250'),  -- Bizcocho de yogur
(10, 25, '2026-10-24 21:02:00.250'),  -- Chocolate walnut brownie
(11, 12, '2026-06-09 16:17:00.250'),  -- Hummus casero
(11, 15, '2026-08-19 12:32:00.250'),  -- My quinoa bowl (privada ajena: B1)
(11, 23, '2026-10-15 15:47:00.250'),  -- Gazpacho andaluz
(11, 29, '2026-11-14 12:47:00.250'),  -- Ensalada de garbanzos para llevar
(12, 4, '2026-09-20 22:17:00.250'),  -- Lentejas estofadas con chorizo
(12, 7, '2026-09-21 01:34:00.500'),  -- Crema de calabaza
(12, 16, '2026-09-21 04:51:00.750'),  -- Lasaña boloñesa
(12, 18, '2026-09-21 08:08:01.000');  -- Caldo galego
