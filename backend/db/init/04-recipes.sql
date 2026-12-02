-- EATSILY: recetas de ejemplo (traducciones, pasos e ingredientes).
-- Generado a mano a partir de una lista de recetas; ids explícitos.
-- Los tiempos de la receta se calculan sumando los pasos (step_type + duration_minutes).
-- root_recipes queda vacío: la app guarda root_recipe_id = NULL al crear.

SET NAMES utf8mb4;

USE `eatsily`;

-- ========== Recipes ==========

INSERT INTO `recipes` (`id_recipe`, `difficulty`, `servings`, `is_public`, `is_lunchbox`, `image_path`, `user_id`, `root_recipe_id`, `created_at`, `updated_at`) VALUES
(1, 'MEDIUM', 4, TRUE, FALSE, 'cd98bb36-c18e-5c8a-a142-6fe5fe182dd8.jpg', 2, NULL, '2026-02-02 19:30:00', '2026-02-02 19:30:00'),  -- Tortilla de patatas
(2, 'MEDIUM', 4, TRUE, FALSE, '05a6606a-e287-5840-b434-cf54a308366d.jpg', 6, NULL, '2026-04-05 13:00:00', '2026-04-05 13:00:00'),  -- Polbo á feira
(3, 'MEDIUM', 8, TRUE, TRUE, NULL, 8, NULL, '2026-05-20 18:15:00', '2026-05-20 18:15:00'),  -- Empanada de atún
(4, 'EASY', 4, TRUE, TRUE, '95210e18-979d-564e-aa06-e0208faefc5b.jpg', 1, NULL, '2026-02-10 12:40:00', '2026-02-10 12:40:00'),  -- Lentejas estofadas con chorizo
(5, 'EASY', 2, TRUE, TRUE, '0109cf36-9a72-526f-99de-3cf6484c0add.jpg', 3, NULL, '2026-03-08 14:10:00', '2026-03-08 14:10:00'),  -- Ensalada César completa
(6, 'MEDIUM', 2, TRUE, FALSE, '6260e850-d572-58f3-9e45-23d5db93e36d.jpg', 4, NULL, '2026-03-15 20:45:00', '2026-03-15 20:45:00'),  -- Prawn pad thai
(7, 'EASY', 4, TRUE, TRUE, '4b8b9be7-8e8b-533e-9530-4b93e3a13368.jpg', 10, NULL, '2026-07-01 11:20:00', '2026-07-01 11:20:00'),  -- Crema de calabaza
(8, 'MEDIUM', 4, TRUE, FALSE, NULL, 2, NULL, '2026-06-14 21:00:00', '2026-06-14 21:00:00'),  -- Merluza en salsa verde con almejas
(9, 'MEDIUM', 2, TRUE, FALSE, '1c05f22a-a54c-58bd-8c5f-3f5a6b5fb87a.jpg', 1, NULL, '2026-02-25 20:00:00', '2026-02-25 20:00:00'),  -- Espaguetis a la carbonara
(10, 'MEDIUM', 4, TRUE, TRUE, 'c0896d82-3010-5ee5-8c04-065b130e4e85.jpg', 7, NULL, '2026-05-02 13:30:00', '2026-05-02 13:30:00'),  -- Pollo al curry con arroz
(11, 'EASY', 20, TRUE, FALSE, '3aa48e08-502c-5702-a0a8-ce033fab5b33.jpg', 10, NULL, '2026-07-18 17:00:00', '2026-07-18 17:00:00'),  -- Galletas de avena y chocolate
(12, 'EASY', 4, TRUE, TRUE, '5ed013e0-b503-550c-81e1-ff15c1b61b88.jpg', 9, NULL, '2026-06-08 10:45:00', '2026-06-08 10:45:00'),  -- Hummus casero
(13, 'EASY', 2, TRUE, FALSE, 'bffbc9ac-e002-58e2-b0e9-92cc10e68b8c.jpg', 3, NULL, '2026-04-22 20:30:00', '2026-04-22 20:30:00'),  -- Salmón al horno con espárragos
(14, 'EASY', 6, TRUE, FALSE, '540b9378-4abb-5476-b106-1305d3037c08.jpg', 6, NULL, '2026-08-03 16:30:00', '2026-08-03 16:30:00'),  -- Arroz con leite
(15, 'EASY', 2, FALSE, TRUE, 'c6c7958e-5a9d-5cc5-b328-b663e95b62fa.jpg', 4, NULL, '2026-08-19 09:15:00', '2026-08-19 09:15:00'),  -- My quinoa bowl
(16, 'HARD', 6, TRUE, FALSE, '1aa79e88-e975-5996-aa7b-e0df9527ac0c.jpg', 1, NULL, '2026-09-02 19:00:00', '2026-09-02 19:00:00'),  -- Lasaña boloñesa
(17, 'HARD', 30, TRUE, FALSE, NULL, 2, NULL, '2026-09-10 18:00:00', '2026-09-10 18:00:00'),  -- Croquetas de jamón
(18, 'EASY', 6, TRUE, TRUE, NULL, 6, NULL, '2026-09-18 13:15:00', '2026-09-18 13:15:00'),  -- Caldo galego
(19, 'MEDIUM', 8, TRUE, FALSE, NULL, 8, NULL, '2026-09-25 17:30:00', '2026-09-25 17:30:00'),  -- Torta de Santiago
(20, 'HARD', 4, TRUE, FALSE, NULL, 7, NULL, '2026-10-01 14:00:00', '2026-10-01 14:00:00'),  -- Paella de marisco
(21, 'EASY', 8, TRUE, FALSE, NULL, 10, NULL, '2026-10-06 18:20:00', '2026-10-06 18:20:00'),  -- Bizcocho de yogur
(22, 'EASY', 2, TRUE, TRUE, 'a7d86120-417b-5d7f-ab37-8242449c9ba1.jpg', 9, NULL, '2026-10-11 20:10:00', '2026-10-11 20:10:00'),  -- Tofu and vegetable stir-fry
(23, 'EASY', 4, TRUE, TRUE, '517866c6-fff9-5529-a674-8e631d339966.jpg', 2, NULL, '2026-10-15 12:30:00', '2026-10-15 12:30:00'),  -- Gazpacho andaluz
(24, 'EASY', 1, FALSE, TRUE, NULL, 3, NULL, '2026-10-19 08:00:00', '2026-10-19 08:00:00'),  -- Mi bocadillo de los lunes
(25, 'MEDIUM', 12, TRUE, FALSE, '18bae742-83dc-5149-93c8-df32155d76ee.jpg', 4, NULL, '2026-10-24 17:45:00', '2026-10-24 17:45:00'),  -- Chocolate walnut brownie
(26, 'MEDIUM', 4, TRUE, FALSE, '8f4177a2-6163-5a16-89cf-ee06e38f58e3.jpg', 1, NULL, '2026-10-29 13:30:00', '2026-10-29 13:30:00'),  -- Pollo asado con patatas y romero
(27, 'HARD', 2, FALSE, FALSE, '9e02d7a7-74fc-56a3-8eb1-d49cc916babf.jpg', 9, NULL, '2026-11-03 21:30:00', '2026-11-03 21:30:00'),  -- Homemade ramen (work in progress)
(28, 'MEDIUM', 12, TRUE, FALSE, NULL, 6, NULL, '2026-11-08 17:00:00', '2026-11-08 17:00:00'),  -- Filloas
(29, 'EASY', 2, TRUE, TRUE, 'fc93d03f-7a19-5647-b2de-378c816114f6.jpg', 7, NULL, '2026-11-14 09:30:00', '2026-11-14 09:30:00'),  -- Ensalada de garbanzos para llevar
(30, 'MEDIUM', 4, TRUE, FALSE, NULL, 8, NULL, '2026-11-20 20:00:00', '2026-11-20 20:00:00');  -- Mexillóns á mariñeira

INSERT INTO `recipe_translations` (`recipe_id`, `locale`, `title`, `description`) VALUES
(1, 'es', 'Tortilla de patatas', 'La clásica tortilla española, jugosa por dentro y con cebolla pochada.'),
(1, 'en', 'Spanish potato omelette', 'The classic Spanish omelette, juicy inside, with slow-cooked onion.'),
(1, 'gl', 'Tortilla de patacas', 'A clásica tortilla, zumenta por dentro e con cebola pochada.'),
(2, 'es', 'Pulpo a la gallega', 'El pulpo de siempre, sobre cachelos, con aceite, pimentón y sal gruesa.'),
(2, 'en', 'Galician-style octopus', 'Traditional octopus on boiled potatoes with olive oil, paprika and coarse salt.'),
(2, 'gl', 'Polbo á feira', 'O polbo de sempre, sobre pataca cocida, con aceite, pementón e sal grosa.'),
(3, 'es', 'Empanada gallega de atún', 'Empanada rellena de atún con un sofrito de pimientos y cebolla.'),
(3, 'gl', 'Empanada de atún', 'Empanada galega recheada de atún e zorza de pementos e cebola.'),
(4, 'es', 'Lentejas estofadas con chorizo', 'Lentejas de cuchara de toda la vida, ideales para llevar en táper.'),
(4, 'en', 'Lentil stew with chorizo', 'Hearty home-style lentils, perfect for a lunchbox.'),
(4, 'gl', 'Lentellas estofadas con chourizo', 'Lentellas de culler de sempre, ideais para levar en tarteira.'),
(5, 'es', 'Ensalada César completa', 'Con pollo a la plancha, picatostes, anchoas y salsa César casera.'),
(5, 'en', 'Classic Caesar salad', 'With grilled chicken, croutons, anchovies and homemade Caesar dressing.'),
(5, 'gl', 'Ensalada César completa', 'Con polo á prancha, pan torrado, anchoas e salsa César caseira.'),
(6, 'es', 'Pad thai de gambas', 'Fideos de arroz salteados con gambas, tofu, huevo y cacahuetes.'),
(6, 'en', 'Prawn pad thai', 'Stir-fried rice noodles with prawns, tofu, egg and crushed peanuts.'),
(7, 'es', 'Crema de calabaza', 'Crema suave de calabaza y zanahoria con un toque de nuez moscada.'),
(7, 'en', 'Pumpkin soup', 'Smooth pumpkin and carrot soup with a hint of nutmeg.'),
(7, 'gl', 'Crema de cabaza', 'Crema suave de cabaza e cenoria cun toque de noz moscada.'),
(8, 'es', 'Merluza en salsa verde con almejas', 'Receta vasca de merluza con almejas en una salsa de ajo, perejil y vino blanco.'),
(9, 'es', 'Espaguetis a la carbonara', 'La carbonara auténtica: huevo, queso y panceta, sin nata.'),
(9, 'en', 'Spaghetti carbonara', 'Authentic carbonara: egg, cheese and pancetta, no cream.'),
(9, 'gl', 'Espaguetes á carbonara', 'A carbonara auténtica: ovo, queixo e panceta, sen nata.'),
(10, 'es', 'Pollo al curry con arroz', 'Muslos de pollo marinados en yogur y curry, guisados con tomate.'),
(10, 'en', 'Chicken curry with rice', 'Chicken thighs marinated in yogurt and curry, simmered with tomato.'),
(11, 'es', 'Galletas de avena y chocolate', 'Galletas crujientes por fuera y tiernas por dentro.'),
(11, 'en', 'Oat and chocolate cookies', 'Crunchy on the outside, soft in the middle.'),
(11, 'gl', 'Galletas de avea e chocolate', 'Galletas crocantes por fóra e tenras por dentro.'),
(12, 'es', 'Hummus casero', 'Crema de garbanzos con tahini, limón y comino.'),
(12, 'en', 'Homemade hummus', 'Chickpea dip with tahini, lemon and cumin.'),
(12, 'gl', 'Hummus caseiro', 'Crema de garavanzos con tahini, limón e comiño.'),
(13, 'es', 'Salmón al horno con espárragos', 'Cena rápida en una sola bandeja.'),
(13, 'en', 'Baked salmon with asparagus', 'A quick one-tray dinner.'),
(13, 'gl', 'Salmón ao forno con espárragos', 'Cea rápida nunha soa bandexa.'),
(14, 'es', 'Arroz con leche', 'El postre de la abuela, cremoso y con canela por encima.'),
(14, 'gl', 'Arroz con leite', 'O doce da avoa, cremoso e con canela por riba.'),
(15, 'en', 'My quinoa bowl', 'Quinoa with avocado, cherry tomatoes, feta and lime. My weekday lunch.'),
(16, 'es', 'Lasaña boloñesa', 'Lasaña de ragú de ternera cocinado a fuego lento y bechamel casera.'),
(16, 'en', 'Lasagne bolognese', 'Lasagne with slow-cooked beef ragù and homemade béchamel.'),
(16, 'gl', 'Lasaña boloñesa', 'Lasaña de ragú de tenreira cociñado a lume lento e bechamel caseira.'),
(17, 'es', 'Croquetas de jamón', 'Croquetas cremosas de jamón serrano, rebozadas a mano. Salen unas 30.'),
(18, 'es', 'Caldo gallego', 'El caldo de grelos de toda la vida, con alubias, patatas y unto.'),
(18, 'en', 'Galician broth', 'Traditional broth with turnip greens, white beans, potatoes and lard.'),
(18, 'gl', 'Caldo galego', 'O caldo de grelos de toda a vida, con feixóns, patacas e unto.'),
(19, 'es', 'Tarta de Santiago', 'Tarta de almendra sin harina, con la cruz de Santiago en azúcar glas.'),
(19, 'en', 'Santiago almond cake', 'Flourless almond cake topped with the Cross of Saint James in icing sugar.'),
(19, 'gl', 'Torta de Santiago', 'Torta de améndoa sen fariña, coa cruz de Santiago en azucre glas.'),
(20, 'es', 'Paella de marisco', 'Paella con gambas, mejillones y calamar, con su socarrat.'),
(20, 'en', 'Seafood paella', 'Paella with prawns, mussels and squid, with a crispy socarrat base.'),
(21, 'es', 'Bizcocho de yogur', 'El bizcocho más fácil: se mide todo con el vaso del yogur.'),
(21, 'en', 'Yogurt sponge cake', 'The easiest sponge cake: everything is measured with the yogurt pot.'),
(21, 'gl', 'Biscoito de iogur', 'O biscoito máis doado: mídese todo co vaso do iogur.'),
(22, 'es', 'Wok de verduras con tofu', 'Salteado rápido de tofu crujiente, verduras y sésamo.'),
(22, 'en', 'Tofu and vegetable stir-fry', 'Quick wok with crispy tofu, vegetables and sesame.'),
(23, 'es', 'Gazpacho andaluz', 'Sopa fría de tomate, pepino y pimiento, perfecta para el verano.'),
(23, 'en', 'Andalusian gazpacho', 'Chilled tomato, cucumber and pepper soup, perfect for summer.'),
(23, 'gl', 'Gazpacho andaluz', 'Sopa fría de tomate, cogombro e pemento, perfecta para o verán.'),
(24, 'es', 'Mi bocadillo de los lunes', 'Bocadillo de jamón cocido y queso tetilla con tomate. Para el trabajo.'),
(25, 'es', 'Brownie de chocolate y nueces', 'Brownie denso de chocolate negro con nueces.'),
(25, 'en', 'Chocolate walnut brownie', 'Fudgy brownie with dark chocolate and walnuts.'),
(26, 'es', 'Pollo asado con patatas y romero', 'Muslos de pollo al horno sobre una cama de patatas, con vino blanco y romero.'),
(26, 'en', 'Roast chicken with potatoes and rosemary', 'Oven-roasted chicken thighs on a bed of potatoes with white wine and rosemary.'),
(26, 'gl', 'Polo asado con patacas e romeu', 'Coxas de polo ao forno sobre unha cama de patacas, con viño branco e romeu.'),
(27, 'en', 'Homemade ramen (work in progress)', 'My attempt at ramen: quick broth, seared pork and marinated eggs. Still tweaking it.'),
(28, 'es', 'Filloas', 'Las crepes gallegas de Carnaval, finas y doradas.'),
(28, 'gl', 'Filloas', 'As filloas de Entroido, finas e douradas.'),
(29, 'es', 'Ensalada de garbanzos para llevar', 'Ensalada mediterránea que mejora de un día para otro.'),
(29, 'en', 'Chickpea salad to go', 'Mediterranean salad that tastes even better the next day.'),
(29, 'gl', 'Ensalada de garavanzos para levar', 'Ensalada mediterránea que mellora dun día para outro.'),
(30, 'es', 'Mejillones a la marinera', 'Mejillones de las rías en una salsa de tomate, vino blanco y pimentón.'),
(30, 'en', 'Mussels marinara', 'Galician mussels in a tomato, white wine and paprika sauce.'),
(30, 'gl', 'Mexillóns á mariñeira', 'Mexillóns das rías nunha salsa de tomate, viño branco e pementón.');

-- ========== Recipe steps ==========

INSERT INTO `recipe_steps` (`id_recipe_step`, `step_number`, `image_path`, `recipe_id`, `duration_minutes`, `step_type`) VALUES
(1, 1, NULL, 1, 10, 'PREPARATION'),
(2, 2, NULL, 1, 20, 'COOKING'),
(3, 3, NULL, 1, 5, 'PREPARATION'),
(4, 4, NULL, 1, 10, 'WAIT'),
(5, 5, NULL, 1, 8, 'COOKING'),
(6, 1, NULL, 2, 5, 'PREPARATION'),
(7, 2, NULL, 2, 45, 'COOKING'),
(8, 3, NULL, 2, 20, 'WAIT'),
(9, 4, NULL, 2, 25, 'COOKING'),
(10, 5, NULL, 2, 10, 'PREPARATION'),
(11, 1, NULL, 3, 10, 'PREPARATION'),
(12, 2, NULL, 3, 25, 'COOKING'),
(13, 3, NULL, 3, 15, 'PREPARATION'),
(14, 4, NULL, 3, 40, 'COOKING'),
(15, 5, NULL, 3, 15, 'WAIT'),
(16, 1, NULL, 4, 10, 'PREPARATION'),
(17, 2, NULL, 4, 10, 'COOKING'),
(18, 3, NULL, 4, 40, 'COOKING'),
(19, 4, NULL, 4, 10, 'WAIT'),
(20, 1, NULL, 5, 10, 'PREPARATION'),
(21, 2, NULL, 5, 12, 'COOKING'),
(22, 3, NULL, 5, 5, 'COOKING'),
(23, 4, NULL, 5, 8, 'PREPARATION'),
(24, 1, NULL, 6, 20, 'WAIT'),
(25, 2, NULL, 6, 10, 'PREPARATION'),
(26, 3, NULL, 6, 4, 'COOKING'),
(27, 4, NULL, 6, 3, 'COOKING'),
(28, 5, NULL, 6, 5, 'COOKING'),
(29, 6, NULL, 6, 3, 'PREPARATION'),
(30, 1, NULL, 7, 10, 'PREPARATION'),
(31, 2, NULL, 7, 8, 'COOKING'),
(32, 3, NULL, 7, 25, 'COOKING'),
(33, 4, NULL, 7, 5, 'PREPARATION'),
(34, 1, NULL, 8, 30, 'WAIT'),
(35, 2, NULL, 8, 5, 'PREPARATION'),
(36, 3, NULL, 8, 3, 'COOKING'),
(37, 4, NULL, 8, 3, 'COOKING'),
(38, 5, NULL, 8, 8, 'COOKING'),
(39, 6, NULL, 8, 2, 'PREPARATION'),
(40, 1, NULL, 9, 10, 'COOKING'),
(41, 2, NULL, 9, 6, 'COOKING'),
(42, 3, NULL, 9, 4, 'PREPARATION'),
(43, 4, NULL, 9, 2, 'PREPARATION'),
(44, 1, NULL, 10, 30, 'WAIT'),
(45, 2, NULL, 10, 5, 'PREPARATION'),
(46, 3, NULL, 10, 8, 'COOKING'),
(47, 4, NULL, 10, 25, 'COOKING'),
(48, 5, NULL, 10, 15, 'COOKING'),
(49, 1, NULL, 11, 10, 'PREPARATION'),
(50, 2, NULL, 11, 5, 'PREPARATION'),
(51, 3, NULL, 11, 30, 'WAIT'),
(52, 4, NULL, 11, 12, 'COOKING'),
(53, 5, NULL, 11, 10, 'WAIT'),
(54, 1, NULL, 12, 5, 'PREPARATION'),
(55, 2, NULL, 12, 5, 'PREPARATION'),
(56, 3, NULL, 12, 2, 'PREPARATION'),
(57, 1, NULL, 13, 5, 'PREPARATION'),
(58, 2, NULL, 13, 15, 'COOKING'),
(59, 3, NULL, 13, 2, 'PREPARATION'),
(60, 1, NULL, 14, 3, 'PREPARATION'),
(61, 2, NULL, 14, 40, 'COOKING'),
(62, 3, NULL, 14, 60, 'WAIT'),
(63, 1, NULL, 15, 15, 'COOKING'),
(64, 2, NULL, 15, 15, 'WAIT'),
(65, 3, NULL, 15, 10, 'PREPARATION'),
(66, 1, NULL, 16, 10, 'PREPARATION'),
(67, 2, NULL, 16, 15, 'COOKING'),
(68, 3, NULL, 16, 60, 'COOKING'),
(69, 4, NULL, 16, 10, 'COOKING'),
(70, 5, NULL, 16, 15, 'PREPARATION'),
(71, 6, NULL, 16, 35, 'COOKING'),
(72, 7, NULL, 16, 15, 'WAIT'),
(73, 1, NULL, 17, 5, 'PREPARATION'),
(74, 2, NULL, 17, 25, 'COOKING'),
(75, 3, NULL, 17, 240, 'WAIT'),
(76, 4, NULL, 17, 30, 'PREPARATION'),
(77, 5, NULL, 17, 15, 'COOKING'),
(78, 1, NULL, 18, 480, 'WAIT'),
(79, 2, NULL, 18, 60, 'COOKING'),
(80, 3, NULL, 18, 20, 'COOKING'),
(81, 4, NULL, 18, 10, 'WAIT'),
(82, 1, NULL, 19, 10, 'PREPARATION'),
(83, 2, NULL, 19, 40, 'COOKING'),
(84, 3, NULL, 19, 30, 'WAIT'),
(85, 4, NULL, 19, 5, 'PREPARATION'),
(86, 1, NULL, 20, 15, 'PREPARATION'),
(87, 2, NULL, 20, 10, 'COOKING'),
(88, 3, NULL, 20, 3, 'COOKING'),
(89, 4, NULL, 20, 18, 'COOKING'),
(90, 5, NULL, 20, 2, 'COOKING'),
(91, 6, NULL, 20, 5, 'WAIT'),
(92, 1, NULL, 21, 10, 'PREPARATION'),
(93, 2, NULL, 21, 40, 'COOKING'),
(94, 3, NULL, 21, 20, 'WAIT'),
(95, 1, NULL, 22, 10, 'PREPARATION'),
(96, 2, NULL, 22, 6, 'COOKING'),
(97, 3, NULL, 22, 6, 'COOKING'),
(98, 4, NULL, 22, 2, 'PREPARATION'),
(99, 1, NULL, 23, 10, 'PREPARATION'),
(100, 2, NULL, 23, 5, 'PREPARATION'),
(101, 3, NULL, 23, 120, 'WAIT'),
(102, 1, NULL, 24, 5, 'PREPARATION'),
(103, 1, NULL, 25, 5, 'COOKING'),
(104, 2, NULL, 25, 10, 'PREPARATION'),
(105, 3, NULL, 25, 25, 'COOKING'),
(106, 4, NULL, 25, 30, 'WAIT'),
(107, 1, NULL, 26, 10, 'PREPARATION'),
(108, 2, NULL, 26, 30, 'WAIT'),
(109, 3, NULL, 26, 55, 'COOKING'),
(110, 4, NULL, 26, 10, 'WAIT'),
(111, 1, NULL, 27, 7, 'COOKING'),
(112, 2, NULL, 27, 120, 'WAIT'),
(113, 3, NULL, 27, 30, 'COOKING'),
(114, 4, NULL, 27, 10, 'COOKING'),
(115, 5, NULL, 27, 4, 'COOKING'),
(116, 6, NULL, 27, 5, 'PREPARATION'),
(117, 1, NULL, 28, 5, 'PREPARATION'),
(118, 2, NULL, 28, 60, 'WAIT'),
(119, 3, NULL, 28, 30, 'COOKING'),
(120, 1, NULL, 29, 10, 'PREPARATION'),
(121, 2, NULL, 29, 30, 'WAIT'),
(122, 1, NULL, 30, 15, 'PREPARATION'),
(123, 2, NULL, 30, 5, 'COOKING'),
(124, 3, NULL, 30, 10, 'COOKING'),
(125, 4, NULL, 30, 5, 'COOKING');

INSERT INTO `recipe_step_translations` (`step_id`, `locale`, `title`, `description`) VALUES
(1, 'es', 'Cortar', 'Pelar las patatas y cortarlas en láminas finas. Picar la cebolla en juliana.'),
(1, 'en', 'Slice', 'Peel the potatoes and cut them into thin slices. Slice the onion thinly.'),
(1, 'gl', 'Cortar', 'Pelar as patacas e cortalas en láminas finas. Picar a cebola en xuliana.'),
(2, 'es', 'Confitar', 'Pochar patata y cebolla en abundante aceite a fuego medio-bajo hasta que estén tiernas. Escurrir.'),
(2, 'en', 'Confit', 'Gently fry potato and onion in plenty of oil over medium-low heat until tender. Drain.'),
(2, 'gl', 'Confitar', 'Pochar pataca e cebola en abundante aceite a lume medio-baixo ata que estean tenras. Escorrer.'),
(3, 'es', 'Mezclar', 'Batir los huevos con sal y mezclarlos con la patata y la cebolla.'),
(3, 'en', 'Mix', 'Beat the eggs with salt and mix them with the potato and onion.'),
(3, 'gl', 'Mesturar', 'Bater os ovos con sal e mesturalos coa pataca e a cebola.'),
(4, 'es', 'Reposar', 'Dejar reposar la mezcla para que la patata absorba el huevo.'),
(4, 'en', 'Rest', 'Let the mixture rest so the potato soaks up the egg.'),
(4, 'gl', 'Repousar', 'Deixar repousar a mestura para que a pataca absorba o ovo.'),
(5, 'es', 'Cuajar', 'Cuajar en una sartén con un poco de aceite, dar la vuelta con un plato y terminar por el otro lado.'),
(5, 'en', 'Set', 'Cook in a pan with a little oil, flip it using a plate and finish the other side.'),
(5, 'gl', 'Callar', 'Callar nunha tixola cun pouco de aceite, darlle a volta cun prato e rematar polo outro lado.'),
(6, 'es', 'Agua', 'Poner a hervir una olla grande con abundante agua.'),
(6, 'en', 'Water', 'Bring a large pot of water to the boil.'),
(6, 'gl', 'Auga', 'Poñer a ferver unha pota grande con abundante auga.'),
(7, 'es', 'Cocer el pulpo', 'Asustar el pulpo tres veces y cocerlo hasta que esté tierno.'),
(7, 'en', 'Cook the octopus', 'Dip the octopus in and out three times, then simmer until tender.'),
(7, 'gl', 'Cocer o polbo', 'Asustar o polbo tres veces e cocelo ata que estea tenro.'),
(8, 'es', 'Reposar', 'Apagar el fuego y dejar el pulpo en el agua para que coja textura.'),
(8, 'en', 'Rest', 'Turn off the heat and leave the octopus in the water.'),
(8, 'gl', 'Repousar', 'Apagar o lume e deixar o polbo na auga para que colla textura.'),
(9, 'es', 'Cachelos', 'Cocer las patatas con piel en la misma agua del pulpo.'),
(9, 'en', 'Potatoes', 'Boil the unpeeled potatoes in the octopus water.'),
(9, 'gl', 'Cachelos', 'Cocer as patacas con pel na mesma auga do polbo.'),
(10, 'es', 'Emplatar', 'Cortar el pulpo con tijeras sobre las patatas y aliñar con aceite, pimentón y sal gruesa.'),
(10, 'en', 'Serve', 'Cut the octopus with scissors over the potatoes and dress with oil, paprika and coarse salt.'),
(10, 'gl', 'Emprazar', 'Cortar o polbo con tesoiras sobre as patacas e aliñar con aceite, pementón e sal grosa.'),
(11, 'es', 'Picar', 'Picar la cebolla y los pimientos en tiras finas.'),
(11, 'gl', 'Picar', 'Picar a cebola e os pementos en tiras finas.'),
(12, 'es', 'Sofrito', 'Pochar la verdura en aceite, añadir el tomate frito y el pimentón y dejar reducir.'),
(12, 'gl', 'Zorza', 'Pochar a verdura en aceite, engadir o tomate frito e o pementón e deixar reducir.'),
(13, 'es', 'Montar', 'Mezclar el sofrito con el atún, extender sobre una lámina de masa, tapar con la otra y cerrar el borde.'),
(13, 'gl', 'Montar', 'Mesturar a zorza co atún, estender sobre unha lámina de masa, tapar coa outra e pechar o bordo.'),
(14, 'es', 'Horno', 'Pintar con huevo batido y hornear a 180 °C hasta que esté dorada.'),
(14, 'gl', 'Forno', 'Pintar con ovo batido e cocer a 180 °C ata que estea dourada.'),
(15, 'es', 'Enfriar', 'Dejar templar antes de cortar.'),
(15, 'gl', 'Arrefriar', 'Deixar temperar antes de cortar.'),
(16, 'es', 'Picar', 'Picar la cebolla, el pimiento y el ajo; cortar la zanahoria, la patata y el chorizo.'),
(16, 'en', 'Chop', 'Chop the onion, pepper and garlic; cut the carrot, potato and chorizo.'),
(16, 'gl', 'Picar', 'Picar a cebola, o pemento e o allo; cortar a cenoria, a pataca e o chourizo.'),
(17, 'es', 'Sofrito', 'Sofreír la verdura en aceite, añadir el chorizo y el pimentón.'),
(17, 'en', 'Base', 'Fry the vegetables in oil, then add the chorizo and paprika.'),
(17, 'gl', 'Refogado', 'Refogar a verdura en aceite, engadir o chourizo e o pementón.'),
(18, 'es', 'Guisar', 'Añadir las lentejas, la patata, el laurel y agua hasta cubrir. Cocer a fuego lento.'),
(18, 'en', 'Simmer', 'Add the lentils, potato, bay leaf and water to cover. Simmer gently.'),
(18, 'gl', 'Guisar', 'Engadir as lentellas, a pataca, o loureiro e auga ata cubrir. Cocer a lume lento.'),
(19, 'es', 'Reposar', 'Dejar reposar tapadas antes de servir.'),
(19, 'en', 'Rest', 'Leave covered to rest before serving.'),
(19, 'gl', 'Repousar', 'Deixar repousar tapadas antes de servir.'),
(20, 'es', 'Salsa', 'Mezclar la mahonesa con la mostaza, la salsa Worcestershire, el zumo de limón y dos anchoas picadas.'),
(20, 'en', 'Dressing', 'Mix the mayonnaise with mustard, Worcestershire sauce, lemon juice and two chopped anchovies.'),
(20, 'gl', 'Salsa', 'Mesturar a maionesa coa mostaza, a salsa Worcestershire, o zume de limón e dúas anchoas picadas.'),
(21, 'es', 'Pollo', 'Hacer el pollo a la plancha y cortarlo en tiras.'),
(21, 'en', 'Chicken', 'Grill the chicken and cut it into strips.'),
(21, 'gl', 'Polo', 'Facer o polo á prancha e cortalo en tiras.'),
(22, 'es', 'Picatostes', 'Dorar el pan en dados con un poco de aceite.'),
(22, 'en', 'Croutons', 'Toast the diced bread with a little oil.'),
(22, 'gl', 'Pan torrado', 'Dourar o pan en dados cun pouco de aceite.'),
(23, 'es', 'Montar', 'Mezclar la lechuga con la salsa y repartir el pollo, los picatostes, el parmesano y las anchoas.'),
(23, 'en', 'Assemble', 'Toss the lettuce with the dressing and top with chicken, croutons, parmesan and anchovies.'),
(23, 'gl', 'Montar', 'Mesturar a leituga coa salsa e repartir o polo, o pan, o parmesano e as anchoas.'),
(24, 'es', 'Remojar', 'Remojar los fideos en agua templada hasta que se ablanden. Escurrir.'),
(24, 'en', 'Soak', 'Soak the rice noodles in warm water until soft. Drain.'),
(25, 'es', 'Preparar', 'Mezclar la soja, el azúcar y el zumo de lima. Picar ajo, cebolleta y cacahuetes; cortar el tofu.'),
(25, 'en', 'Prep', 'Mix soy sauce, sugar and lime juice. Chop garlic, spring onion and peanuts; dice the tofu.'),
(26, 'es', 'Gambas', 'Saltear el ajo, el tofu y las gambas en el wok muy caliente.'),
(26, 'en', 'Prawns', 'Stir-fry the garlic, tofu and prawns in a very hot wok.'),
(27, 'es', 'Huevo', 'Apartar a un lado y revolver los huevos.'),
(27, 'en', 'Egg', 'Push everything aside and scramble the eggs.'),
(28, 'es', 'Fideos', 'Añadir los fideos y la salsa y saltear hasta que se impregnen.'),
(28, 'en', 'Noodles', 'Add the noodles and sauce and toss until coated.'),
(29, 'es', 'Servir', 'Servir con cacahuetes, cebolleta, cilantro y un gajo de lima.'),
(29, 'en', 'Serve', 'Top with peanuts, spring onion, coriander and a lime wedge.'),
(30, 'es', 'Trocear', 'Pelar y trocear la calabaza, la zanahoria, el puerro y la patata.'),
(30, 'en', 'Chop', 'Peel and chop the pumpkin, carrot, leek and potato.'),
(30, 'gl', 'Trocear', 'Pelar e trocear a cabaza, a cenoria, o porro e a pataca.'),
(31, 'es', 'Rehogar', 'Rehogar el puerro en aceite y añadir el resto de la verdura.'),
(31, 'en', 'Sweat', 'Sweat the leek in oil, then add the rest of the vegetables.'),
(31, 'gl', 'Rustrir', 'Rustrir o porro en aceite e engadir o resto da verdura.'),
(32, 'es', 'Cocer', 'Cubrir con el caldo y cocer hasta que todo esté tierno.'),
(32, 'en', 'Simmer', 'Cover with the stock and simmer until everything is tender.'),
(32, 'gl', 'Cocer', 'Cubrir co caldo e cocer ata que todo estea tenro.'),
(33, 'es', 'Triturar', 'Triturar con la nata, la nuez moscada y la sal.'),
(33, 'en', 'Blend', 'Blend with the cream, nutmeg and salt.'),
(33, 'gl', 'Triturar', 'Triturar coa nata, a noz moscada e o sal.'),
(34, 'es', 'Purgar las almejas', 'Dejar las almejas en agua fría con sal para que suelten la arena.'),
(35, 'es', 'Sazonar', 'Salar los lomos de merluza y picar el perejil.'),
(36, 'es', 'Ajo', 'Dorar el ajo laminado en el aceite a fuego suave.'),
(37, 'es', 'Salsa', 'Añadir la harina, remover, y mojar con el vino y el caldo de pescado.'),
(38, 'es', 'Merluza y almejas', 'Incorporar la merluza y las almejas y mover la cazuela en vaivén hasta que ligue la salsa.'),
(39, 'es', 'Terminar', 'Espolvorear el perejil y servir en la misma cazuela.'),
(40, 'es', 'Cocer la pasta', 'Cocer los espaguetis en agua con sal hasta que estén al dente.'),
(40, 'en', 'Boil the pasta', 'Boil the spaghetti in salted water until al dente.'),
(40, 'gl', 'Cocer a pasta', 'Cocer os espaguetes en auga con sal ata que estean ao dente.'),
(41, 'es', 'Panceta', 'Dorar la panceta en una sartén sin aceite.'),
(41, 'en', 'Pancetta', 'Fry the pancetta in a dry pan until golden.'),
(41, 'gl', 'Panceta', 'Dourar a panceta nunha tixola sen aceite.'),
(42, 'es', 'Salsa', 'Batir los huevos con el parmesano y mucha pimienta.'),
(42, 'en', 'Sauce', 'Beat the eggs with the parmesan and plenty of pepper.'),
(42, 'gl', 'Salsa', 'Bater os ovos co parmesano e moita pementa.'),
(43, 'es', 'Mezclar', 'Fuera del fuego, mezclar la pasta con la panceta y la salsa, añadiendo un poco de agua de cocción.'),
(43, 'en', 'Combine', 'Off the heat, toss the pasta with the pancetta and sauce, adding a splash of cooking water.'),
(43, 'gl', 'Mesturar', 'Fóra do lume, mesturar a pasta coa panceta e a salsa, engadindo un pouco de auga de cocción.'),
(44, 'es', 'Marinar', 'Marinar el pollo troceado con el yogur y la mitad del curry.'),
(44, 'en', 'Marinate', 'Marinate the diced chicken with the yogurt and half of the curry.'),
(45, 'es', 'Picar', 'Picar la cebolla, el ajo y el jengibre.'),
(45, 'en', 'Chop', 'Chop the onion, garlic and ginger.'),
(46, 'es', 'Sofrito', 'Sofreír la cebolla, el ajo y el jengibre con el resto del curry.'),
(46, 'en', 'Base', 'Fry the onion, garlic and ginger with the rest of the curry.'),
(47, 'es', 'Guisar', 'Añadir el pollo y el tomate y guisar a fuego lento.'),
(47, 'en', 'Simmer', 'Add the chicken and tomato and simmer gently.'),
(48, 'es', 'Arroz', 'Cocer el arroz y servir con el curry y el cilantro.'),
(48, 'en', 'Rice', 'Cook the rice and serve with the curry and coriander.'),
(49, 'es', 'Batir', 'Batir la mantequilla blanda con el azúcar, el huevo y la vainilla.'),
(49, 'en', 'Cream', 'Cream the soft butter with the sugar, egg and vanilla.'),
(49, 'gl', 'Bater', 'Bater a manteiga branda co azucre, o ovo e a vainilla.'),
(50, 'es', 'Masa', 'Añadir la avena, la harina, la levadura y el chocolate troceado.'),
(50, 'en', 'Dough', 'Add the oats, flour, baking powder and chopped chocolate.'),
(50, 'gl', 'Masa', 'Engadir a avea, a fariña, o fermento e o chocolate troceado.'),
(51, 'es', 'Enfriar la masa', 'Refrigerar la masa para que no se extienda en el horno.'),
(51, 'en', 'Chill', 'Chill the dough so it does not spread in the oven.'),
(51, 'gl', 'Arrefriar a masa', 'Refrixerar a masa para que non se estenda no forno.'),
(52, 'es', 'Hornear', 'Formar bolitas y hornear a 180 °C.'),
(52, 'en', 'Bake', 'Shape into balls and bake at 180 °C.'),
(52, 'gl', 'Cocer', 'Facer boliñas e cocer no forno a 180 °C.'),
(53, 'es', 'Enfriar', 'Dejar enfriar sobre una rejilla.'),
(53, 'en', 'Cool', 'Leave to cool on a rack.'),
(53, 'gl', 'Arrefriar', 'Deixar arrefriar sobre unha reixa.'),
(54, 'es', 'Preparar', 'Escurrir y enjuagar los garbanzos cocidos. Exprimir el limón.'),
(54, 'en', 'Prep', 'Drain and rinse the cooked chickpeas. Juice the lemon.'),
(54, 'gl', 'Preparar', 'Escorrer e enxaugar os garavanzos cocidos. Espremer o limón.'),
(55, 'es', 'Triturar', 'Triturar todo con un chorrito de agua fría hasta que quede muy fino.'),
(55, 'en', 'Blend', 'Blend everything with a splash of cold water until very smooth.'),
(55, 'gl', 'Triturar', 'Triturar todo cun chisco de auga fría ata que quede moi fino.'),
(56, 'es', 'Servir', 'Servir con un hilo de aceite y pimentón por encima.'),
(56, 'en', 'Serve', 'Serve with a drizzle of oil and paprika on top.'),
(56, 'gl', 'Servir', 'Servir cun fío de aceite e pementón por riba.'),
(57, 'es', 'Bandeja', 'Colocar el salmón y los espárragos en una bandeja con ajo, aceite, sal y eneldo.'),
(57, 'en', 'Tray', 'Place the salmon and asparagus on a tray with garlic, oil, salt and dill.'),
(57, 'gl', 'Bandexa', 'Colocar o salmón e os espárragos nunha bandexa con allo, aceite, sal e eneldo.'),
(58, 'es', 'Hornear', 'Hornear a 200 °C.'),
(58, 'en', 'Bake', 'Bake at 200 °C.'),
(58, 'gl', 'Forno', 'Cocer no forno a 200 °C.'),
(59, 'es', 'Servir', 'Servir con unas gotas de limón.'),
(59, 'en', 'Serve', 'Serve with a squeeze of lemon.'),
(59, 'gl', 'Servir', 'Servir cunhas gotas de limón.'),
(60, 'es', 'Aromatizar', 'Calentar la leche con la piel del limón y una rama de canela.'),
(60, 'gl', 'Aromatizar', 'Quentar o leite coa pel do limón e un pau de canela.'),
(61, 'es', 'Cocer', 'Añadir el arroz y cocer a fuego bajo sin dejar de remover. Añadir el azúcar al final.'),
(61, 'gl', 'Cocer', 'Engadir o arroz e cocer a lume baixo sen deixar de remexer. Engadir o azucre ao final.'),
(62, 'es', 'Enfriar', 'Dejar enfriar y espolvorear canela antes de servir.'),
(62, 'gl', 'Arrefriar', 'Deixar arrefriar e espolvorear canela antes de servir.'),
(63, 'en', 'Quinoa', 'Rinse the quinoa and cook it in twice its volume of water.'),
(64, 'en', 'Cool', 'Spread it out to cool down.'),
(65, 'en', 'Assemble', 'Chop the vegetables, crumble the feta and dress everything with lime and oil.'),
(66, 'es', 'Picar', 'Picar muy fino la cebolla, la zanahoria y el apio.'),
(66, 'en', 'Chop', 'Finely chop the onion, carrot and celery.'),
(66, 'gl', 'Picar', 'Picar moi fino a cebola, a cenoria e o apio.'),
(67, 'es', 'Dorar', 'Pochar la verdura en aceite y dorar la carne picada.'),
(67, 'en', 'Brown', 'Soften the vegetables in oil and brown the mince.'),
(67, 'gl', 'Dourar', 'Pochar a verdura en aceite e dourar a carne picada.'),
(68, 'es', 'Ragú', 'Añadir el vino, dejar evaporar, incorporar el tomate y cocer a fuego muy lento.'),
(68, 'en', 'Ragù', 'Add the wine, let it evaporate, add the tomato and simmer very gently.'),
(68, 'gl', 'Ragú', 'Engadir o viño, deixar evaporar, incorporar o tomate e cocer a lume moi lento.'),
(69, 'es', 'Bechamel', 'Tostar la harina en la mantequilla, añadir la leche poco a poco y la nuez moscada.'),
(69, 'en', 'Béchamel', 'Cook the flour in the butter, slowly whisk in the milk and add nutmeg.'),
(69, 'gl', 'Bechamel', 'Tostar a fariña na manteiga, engadir o leite aos poucos e a noz moscada.'),
(70, 'es', 'Montar', 'Alternar capas de pasta, ragú y bechamel. Terminar con bechamel y queso.'),
(70, 'en', 'Assemble', 'Layer pasta, ragù and béchamel. Finish with béchamel and cheese.'),
(70, 'gl', 'Montar', 'Alternar capas de pasta, ragú e bechamel. Rematar con bechamel e queixo.'),
(71, 'es', 'Hornear', 'Hornear a 190 °C hasta que esté gratinada.'),
(71, 'en', 'Bake', 'Bake at 190 °C until golden.'),
(71, 'gl', 'Forno', 'Cocer no forno a 190 °C ata que estea gratinada.'),
(72, 'es', 'Reposar', 'Dejar reposar antes de cortar para que no se desmorone.'),
(72, 'en', 'Rest', 'Let it rest before cutting so it holds together.'),
(72, 'gl', 'Repousar', 'Deixar repousar antes de cortar para que non se esfarele.'),
(73, 'es', 'Picar', 'Picar la cebolla y el jamón muy finos.'),
(74, 'es', 'Masa', 'Pochar la cebolla en la mantequilla, añadir el jamón y la harina, y la leche poco a poco sin dejar de remover hasta que la masa se despegue.'),
(75, 'es', 'Enfriar', 'Extender la masa en una fuente, tapar a piel y refrigerar al menos 4 horas.'),
(76, 'es', 'Formar', 'Formar las croquetas y pasarlas por huevo batido y pan rallado.'),
(77, 'es', 'Freír', 'Freír en tandas en aceite muy caliente y escurrir sobre papel.'),
(78, 'es', 'Remojo', 'Dejar las alubias en remojo la noche anterior.'),
(78, 'en', 'Soak', 'Soak the beans overnight.'),
(78, 'gl', 'Remollo', 'Deixar os feixóns a remollo a noite anterior.'),
(79, 'es', 'Alubias', 'Cocer las alubias con el unto y el chorizo en abundante agua.'),
(79, 'en', 'Beans', 'Simmer the beans with the lard and chorizo in plenty of water.'),
(79, 'gl', 'Feixóns', 'Cocer os feixóns co unto e o chourizo en abundante auga.'),
(80, 'es', 'Grelos y patatas', 'Añadir las patatas cascadas y los grelos picados y cocer hasta que estén tiernos.'),
(80, 'en', 'Greens and potatoes', 'Add the potatoes in chunks and the chopped greens and cook until tender.'),
(80, 'gl', 'Grelos e patacas', 'Engadir as patacas cascadas e os grelos picados e cocer ata que estean tenros.'),
(81, 'es', 'Reposar', 'Dejar reposar fuera del fuego para que coja cuerpo.'),
(81, 'en', 'Rest', 'Rest off the heat so it thickens.'),
(81, 'gl', 'Repousar', 'Deixar repousar fóra do lume para que colla corpo.'),
(82, 'es', 'Masa', 'Batir los huevos con el azúcar y añadir la almendra molida, la ralladura de limón y la canela.'),
(82, 'en', 'Batter', 'Whisk the eggs with the sugar, then add the ground almonds, lemon zest and cinnamon.'),
(82, 'gl', 'Masa', 'Bater os ovos co azucre e engadir a améndoa moída, a reladura de limón e a canela.'),
(83, 'es', 'Horno', 'Verter en un molde engrasado con mantequilla y hornear a 180 °C.'),
(83, 'en', 'Bake', 'Pour into a buttered tin and bake at 180 °C.'),
(83, 'gl', 'Forno', 'Verter nun molde untado con manteiga e cocer a 180 °C.'),
(84, 'es', 'Enfriar', 'Dejar enfriar en el molde.'),
(84, 'en', 'Cool', 'Leave to cool in the tin.'),
(84, 'gl', 'Arrefriar', 'Deixar arrefriar no molde.'),
(85, 'es', 'Decorar', 'Colocar la plantilla de la cruz en el centro y espolvorear el azúcar glas.'),
(85, 'en', 'Decorate', 'Place the cross stencil in the centre and dust with icing sugar.'),
(85, 'gl', 'Decorar', 'Poñer o molde da cruz no centro e espolvorear o azucre glas.'),
(86, 'es', 'Limpiar', 'Limpiar los mejillones y el calamar; rallar el tomate y picar el pimiento y el ajo.'),
(86, 'en', 'Clean', 'Clean the mussels and squid; grate the tomato and chop the pepper and garlic.'),
(87, 'es', 'Sofrito', 'Dorar el calamar en la paellera, añadir el pimiento, el ajo, el tomate y el pimentón.'),
(87, 'en', 'Sofrito', 'Brown the squid in the paella pan, then add pepper, garlic, tomato and paprika.'),
(88, 'es', 'Nacarar', 'Añadir el arroz y remover para que se impregne.'),
(88, 'en', 'Toast the rice', 'Add the rice and stir to coat it.'),
(89, 'es', 'Cocer', 'Verter el caldo caliente con el azafrán, repartir el arroz y no volver a remover. Colocar gambas y mejillones a mitad de cocción.'),
(89, 'en', 'Cook', 'Pour in the hot stock with saffron, spread the rice and do not stir again. Add prawns and mussels halfway.'),
(90, 'es', 'Socarrat', 'Subir el fuego al final hasta que el fondo cruja.'),
(90, 'en', 'Socarrat', 'Turn up the heat at the end until the bottom crackles.'),
(91, 'es', 'Reposar', 'Tapar con un paño y dejar reposar. Servir con limón.'),
(91, 'en', 'Rest', 'Cover with a cloth and let rest. Serve with lemon.'),
(92, 'es', 'Mezclar', 'Batir los huevos con el azúcar, añadir el yogur, el aceite, la ralladura y por último la harina con la levadura.'),
(92, 'en', 'Mix', 'Whisk the eggs with the sugar, add the yogurt, oil and zest, and finally the flour and baking powder.'),
(92, 'gl', 'Mesturar', 'Bater os ovos co azucre, engadir o iogur, o aceite, a reladura e por último a fariña co fermento.'),
(93, 'es', 'Hornear', 'Hornear a 180 °C sin abrir el horno los primeros 30 minutos.'),
(93, 'en', 'Bake', 'Bake at 180 °C without opening the oven for the first 30 minutes.'),
(93, 'gl', 'Forno', 'Cocer a 180 °C sen abrir o forno os primeiros 30 minutos.'),
(94, 'es', 'Enfriar', 'Desmoldar en templado y dejar enfriar.'),
(94, 'en', 'Cool', 'Unmould while warm and leave to cool.'),
(94, 'gl', 'Arrefriar', 'Desenformar en morno e deixar arrefriar.'),
(95, 'es', 'Preparar', 'Cortar el tofu en dados y la verdura en tiras. Rallar el jengibre y el ajo.'),
(95, 'en', 'Prep', 'Cut the tofu into cubes and the vegetables into strips. Grate the ginger and garlic.'),
(96, 'es', 'Tofu', 'Dorar el tofu en el wok hasta que esté crujiente y reservar.'),
(96, 'en', 'Tofu', 'Fry the tofu in the wok until crispy and set aside.'),
(97, 'es', 'Verduras', 'Saltear la verdura con el jengibre y el ajo a fuego fuerte.'),
(97, 'en', 'Vegetables', 'Stir-fry the vegetables with ginger and garlic over high heat.'),
(98, 'es', 'Terminar', 'Volver a añadir el tofu, la soja y el aceite de sésamo, y espolvorear sésamo.'),
(98, 'en', 'Finish', 'Return the tofu, add soy sauce and sesame oil, and sprinkle with sesame seeds.'),
(99, 'es', 'Trocear', 'Lavar y trocear el tomate, el pimiento y el pepino. Remojar el pan.'),
(99, 'en', 'Chop', 'Wash and chop the tomato, pepper and cucumber. Soak the bread.'),
(99, 'gl', 'Trocear', 'Lavar e trocear o tomate, o pemento e o cogombro. Remollar o pan.'),
(100, 'es', 'Triturar', 'Triturar todo con el ajo, el aceite, el vinagre y la sal, y colar.'),
(100, 'en', 'Blend', 'Blend everything with the garlic, oil, vinegar and salt, then strain.'),
(100, 'gl', 'Triturar', 'Triturar todo co allo, o aceite, o vinagre e o sal, e coar.'),
(101, 'es', 'Enfriar', 'Refrigerar al menos dos horas antes de servir.'),
(101, 'en', 'Chill', 'Chill for at least two hours before serving.'),
(101, 'gl', 'Arrefriar', 'Refrixerar polo menos dúas horas antes de servir.'),
(102, 'es', 'Montar', 'Abrir el pan, untar el tomate, añadir un hilo de aceite, el jamón y el queso.'),
(103, 'es', 'Fundir', 'Fundir el chocolate con la mantequilla al baño maría.'),
(103, 'en', 'Melt', 'Melt the chocolate with the butter over a bain-marie.'),
(104, 'es', 'Masa', 'Incorporar el azúcar y los huevos, y después la harina, el cacao, la vainilla y las nueces troceadas.'),
(104, 'en', 'Batter', 'Whisk in the sugar and eggs, then fold in the flour, cocoa, vanilla and chopped walnuts.'),
(105, 'es', 'Hornear', 'Hornear a 180 °C; el centro debe quedar algo blando.'),
(105, 'en', 'Bake', 'Bake at 180 °C; the centre should still be slightly soft.'),
(106, 'es', 'Enfriar', 'Dejar enfriar del todo antes de cortar en cuadrados.'),
(106, 'en', 'Cool', 'Cool completely before cutting into squares.'),
(107, 'es', 'Preparar', 'Cortar las patatas en rodajas y la cebolla en aros; salar el pollo.'),
(107, 'en', 'Prep', 'Slice the potatoes and onion; season the chicken.'),
(107, 'gl', 'Preparar', 'Cortar as patacas en rodas e a cebola en aros; salgar o polo.'),
(108, 'es', 'Marinar', 'Marinar el pollo con el limón, el ajo machacado, el romero y el aceite.'),
(108, 'en', 'Marinate', 'Marinate the chicken with lemon, crushed garlic, rosemary and oil.'),
(108, 'gl', 'Marinar', 'Marinar o polo co limón, o allo machacado, o romeu e o aceite.'),
(109, 'es', 'Asar', 'Asar a 200 °C sobre las patatas, regando con el vino a mitad.'),
(109, 'en', 'Roast', 'Roast at 200 °C over the potatoes, adding the wine halfway through.'),
(109, 'gl', 'Asar', 'Asar a 200 °C sobre as patacas, regando co viño a metade.'),
(110, 'es', 'Reposar', 'Dejar reposar fuera del horno antes de servir.'),
(110, 'en', 'Rest', 'Rest out of the oven before serving.'),
(110, 'gl', 'Repousar', 'Deixar repousar fóra do forno antes de servir.'),
(111, 'en', 'Eggs', 'Boil the eggs for 6.5 minutes and cool them in iced water.'),
(112, 'en', 'Marinate eggs', 'Peel the eggs and marinate them in half the soy sauce with some water.'),
(113, 'en', 'Broth', 'Simmer the stock with ginger, garlic, mushrooms and the rest of the soy sauce.'),
(114, 'en', 'Pork', 'Sear the pork loin and slice it thinly.'),
(115, 'en', 'Noodles', 'Cook the noodles and drain them.'),
(116, 'en', 'Assemble', 'Noodles, hot broth, pork, halved eggs, spring onion and a few drops of sesame oil.'),
(117, 'es', 'Masa', 'Batir los huevos con la leche, el azúcar y la sal, y añadir la harina hasta que no queden grumos.'),
(117, 'gl', 'Masa', 'Bater os ovos co leite, o azucre e o sal, e engadir a fariña ata que non queden grumos.'),
(118, 'es', 'Reposar', 'Dejar reposar la masa en la nevera.'),
(118, 'gl', 'Repousar', 'Deixar repousar a masa na neveira.'),
(119, 'es', 'Hacer las filloas', 'Untar la sartén con la manteca, echar una capa fina de masa y darle la vuelta cuando se despegue.'),
(119, 'gl', 'Facer as filloas', 'Untar a filloeira co unto, botar unha capa fina de masa e darlle a volta cando se despegue.'),
(120, 'es', 'Mezclar', 'Escurrir los garbanzos, trocear la verdura y el queso, y aliñar con aceite, vinagre y orégano.'),
(120, 'en', 'Mix', 'Drain the chickpeas, chop the vegetables and cheese, and dress with oil, vinegar and oregano.'),
(120, 'gl', 'Mesturar', 'Escorrer os garavanzos, trocear a verdura e o queixo, e aliñar con aceite, vinagre e ourego.'),
(121, 'es', 'Marinar', 'Dejar en la nevera para que se mezclen los sabores.'),
(121, 'en', 'Marinate', 'Leave in the fridge so the flavours come together.'),
(121, 'gl', 'Marinar', 'Deixar na neveira para que se mesturen os sabores.'),
(122, 'es', 'Limpiar', 'Limpiar los mejillones y quitarles las barbas.'),
(122, 'en', 'Clean', 'Scrub the mussels and remove the beards.'),
(122, 'gl', 'Limpar', 'Limpar os mexillóns e quitarlles as barbas.'),
(123, 'es', 'Abrir', 'Abrir los mejillones al vapor con el vino y el laurel. Reservar el caldo.'),
(123, 'en', 'Steam', 'Steam the mussels open with the wine and bay leaf. Keep the liquid.'),
(123, 'gl', 'Abrir', 'Abrir os mexillóns ao vapor co viño e o loureiro. Reservar o caldo.'),
(124, 'es', 'Salsa', 'Pochar la cebolla y el ajo, añadir la harina, el pimentón, el tomate y el caldo colado.'),
(124, 'en', 'Sauce', 'Soften the onion and garlic, add the flour, paprika, tomato and the strained liquid.'),
(124, 'gl', 'Salsa', 'Pochar a cebola e o allo, engadir a fariña, o pementón, o tomate e o caldo coado.'),
(125, 'es', 'Juntar', 'Añadir los mejillones a la salsa, espolvorear el perejil y servir.'),
(125, 'en', 'Combine', 'Add the mussels to the sauce, sprinkle with parsley and serve.'),
(125, 'gl', 'Xuntar', 'Engadir os mexillóns á salsa, espolvorear o perexil e servir.');

-- ========== Recipe ingredients ==========

INSERT INTO `recipe_ingredients` (`id_recipe_ingredient`, `quantity`, `notes`, `recipe_id`, `ingredient_id`, `measurement_unit_id`) VALUES
(1, 600.00, NULL, 1, 17, 1),  -- potato
(2, 6.00, NULL, 1, 2, 7),  -- egg
(3, 1.00, NULL, 1, 9, 7),  -- onion
(4, 200.00, NULL, 1, 7, 3),  -- olive oil
(5, 1.00, NULL, 1, 6, 9),  -- salt
(6, 2.00, NULL, 2, 64, 2),  -- octopus
(7, 800.00, NULL, 2, 17, 1),  -- potato
(8, 60.00, NULL, 2, 7, 3),  -- olive oil
(9, 1.00, NULL, 2, 93, 5),  -- sweet paprika
(10, 1.00, NULL, 2, 94, 5),  -- hot paprika
(11, 1.00, NULL, 2, 6, 9),  -- salt
(12, 600.00, NULL, 3, 143, 1),  -- empanada dough
(13, 400.00, NULL, 3, 19, 1),  -- tuna
(14, 2.00, NULL, 3, 9, 7),  -- onion
(15, 1.00, NULL, 3, 21, 7),  -- green pepper
(16, 1.00, NULL, 3, 22, 7),  -- red pepper
(17, 200.00, NULL, 3, 154, 1),  -- tomato sauce
(18, 2.00, NULL, 3, 2, 7),  -- egg
(19, 4.00, NULL, 3, 7, 6),  -- olive oil
(20, 1.00, NULL, 3, 93, 5),  -- sweet paprika
(21, 300.00, NULL, 4, 88, 1),  -- lentils
(22, 150.00, NULL, 4, 49, 1),  -- chorizo
(23, 2.00, NULL, 4, 18, 7),  -- carrot
(24, 2.00, NULL, 4, 17, 7),  -- potato
(25, 1.00, NULL, 4, 9, 7),  -- onion
(26, 1.00, NULL, 4, 21, 7),  -- green pepper
(27, 2.00, NULL, 4, 8, 7),  -- garlic
(28, 1.00, NULL, 4, 93, 5),  -- sweet paprika
(29, 1.00, NULL, 4, 129, 7),  -- bay leaf
(30, 2.00, NULL, 4, 7, 6),  -- olive oil
(31, 1.00, NULL, 4, 6, 9),  -- salt
(32, 300.00, NULL, 5, 20, 1),  -- lettuce
(33, 300.00, NULL, 5, 11, 1),  -- Sesame
(34, 2.00, NULL, 5, 138, 8),  -- bread
(35, 40.00, NULL, 5, 4, 1),  -- parmesan cheese
(36, 4.00, NULL, 5, 66, 7),  -- anchovies
(37, 3.00, NULL, 5, 153, 6),  -- mayonnaise
(38, 1.00, NULL, 5, 152, 5),  -- Dijon mustard
(39, 1.00, NULL, 5, 159, 5),  -- Worcestershire sauce
(40, 0.50, NULL, 5, 13, 7),  -- Lupin
(41, 2.00, NULL, 5, 7, 6),  -- olive oil
(42, 200.00, NULL, 6, 85, 1),  -- rice noodles
(43, 250.00, NULL, 6, 61, 1),  -- prawns
(44, 2.00, NULL, 6, 2, 7),  -- egg
(45, 150.00, NULL, 6, 90, 1),  -- tofu
(46, 40.00, NULL, 6, 119, 1),  -- peanuts
(47, 3.00, NULL, 6, 151, 6),  -- soy sauce
(48, 1.00, NULL, 6, 109, 7),  -- lime
(49, 2.00, NULL, 6, 36, 7),  -- spring onion
(50, 2.00, NULL, 6, 8, 7),  -- garlic
(51, 1.00, NULL, 6, 165, 6),  -- brown sugar
(52, 2.00, NULL, 6, 125, 6),  -- sunflower oil
(53, 1.00, NULL, 6, 132, 9),  -- coriander
(54, 800.00, NULL, 7, 30, 1),  -- pumpkin
(55, 2.00, NULL, 7, 18, 7),  -- carrot
(56, 1.00, NULL, 7, 25, 7),  -- leek
(57, 1.00, NULL, 7, 17, 7),  -- potato
(58, 750.00, NULL, 7, 147, 3),  -- vegetable stock
(59, 100.00, NULL, 7, 69, 3),  -- cream
(60, 2.00, NULL, 7, 7, 6),  -- olive oil
(61, 1.00, NULL, 7, 97, 9),  -- nutmeg
(62, 1.00, NULL, 7, 6, 9),  -- salt
(63, 800.00, 'en lomos', 8, 57, 1),  -- hake
(64, 300.00, NULL, 8, 65, 1),  -- clams
(65, 4.00, 'laminados', 8, 8, 7),  -- garlic
(66, 1.00, 'un manojo pequeño', 8, 130, 7),  -- parsley
(67, 100.00, NULL, 8, 144, 3),  -- white wine
(68, 250.00, NULL, 8, 149, 3),  -- fish stock
(69, 1.00, NULL, 8, 15, 6),  -- flour
(70, 4.00, NULL, 8, 7, 6),  -- olive oil
(71, 1.00, NULL, 8, 6, 9),  -- salt
(72, 200.00, NULL, 9, 1, 1),  -- spaghetti
(73, 3.00, NULL, 9, 2, 7),  -- egg
(74, 100.00, NULL, 9, 3, 1),  -- pancetta
(75, 50.00, NULL, 9, 4, 1),  -- parmesan cheese
(76, 1.00, NULL, 9, 5, 9),  -- black pepper
(77, 1.00, NULL, 9, 6, 9),  -- salt
(78, 700.00, NULL, 10, 48, 1),  -- chicken thighs
(79, 1.00, NULL, 10, 9, 7),  -- onion
(80, 2.00, NULL, 10, 8, 7),  -- garlic
(81, 10.00, NULL, 10, 102, 1),  -- ginger
(82, 2.00, NULL, 10, 98, 6),  -- curry powder
(83, 200.00, NULL, 10, 155, 1),  -- crushed tomatoes
(84, 125.00, NULL, 10, 70, 1),  -- plain yogurt
(85, 300.00, NULL, 10, 12, 1),  -- Sulphites
(86, 2.00, NULL, 10, 125, 6),  -- sunflower oil
(87, 1.00, NULL, 10, 132, 9),  -- coriander
(88, 150.00, NULL, 11, 80, 1),  -- rolled oats
(89, 100.00, NULL, 11, 15, 1),  -- flour
(90, 100.00, NULL, 11, 14, 1),  -- Molluscs
(91, 80.00, NULL, 11, 165, 1),  -- brown sugar
(92, 1.00, NULL, 11, 2, 7),  -- egg
(93, 100.00, NULL, 11, 166, 1),  -- dark chocolate
(94, 1.00, NULL, 11, 168, 5),  -- baking powder
(95, 1.00, NULL, 11, 170, 5),  -- vanilla extract
(96, 400.00, NULL, 12, 87, 1),  -- chickpeas
(97, 2.00, NULL, 12, 156, 6),  -- tahini
(98, 1.00, NULL, 12, 13, 7),  -- Lupin
(99, 1.00, NULL, 12, 8, 7),  -- garlic
(100, 1.00, NULL, 12, 95, 5),  -- cumin
(101, 3.00, NULL, 12, 7, 6),  -- olive oil
(102, 1.00, NULL, 12, 93, 9),  -- sweet paprika
(103, 1.00, NULL, 12, 6, 9),  -- salt
(104, 400.00, NULL, 13, 58, 1),  -- salmon
(105, 250.00, NULL, 13, 41, 1),  -- asparagus
(106, 1.00, NULL, 13, 13, 7),  -- Lupin
(107, 2.00, NULL, 13, 7, 6),  -- olive oil
(108, 1.00, NULL, 13, 136, 9),  -- dill
(109, 1.00, NULL, 13, 8, 7),  -- garlic
(110, 1.00, NULL, 13, 6, 9),  -- salt
(111, 150.00, NULL, 14, 12, 1),  -- Sulphites
(112, 1.00, NULL, 14, 16, 4),  -- milk
(113, 120.00, NULL, 14, 164, 1),  -- sugar
(114, 1.00, NULL, 14, 13, 7),  -- Lupin
(115, 1.00, NULL, 14, 96, 5),  -- cinnamon
(116, 150.00, NULL, 15, 81, 1),  -- quinoa
(117, 1.00, NULL, 15, 37, 7),  -- avocado
(118, 150.00, NULL, 15, 40, 1),  -- cherry tomatoes
(119, 0.50, NULL, 15, 29, 7),  -- cucumber
(120, 0.50, NULL, 15, 39, 7),  -- red onion
(121, 80.00, NULL, 15, 76, 1),  -- feta cheese
(122, 1.00, 'juiced', 15, 109, 7),  -- lime
(123, 2.00, NULL, 15, 7, 6),  -- olive oil
(124, 1.00, NULL, 15, 135, 9),  -- mint
(125, 250.00, NULL, 16, 78, 1),  -- lasagne sheets
(126, 500.00, NULL, 16, 46, 1),  -- minced beef
(127, 1.00, NULL, 16, 9, 7),  -- onion
(128, 1.00, NULL, 16, 18, 7),  -- carrot
(129, 1.00, NULL, 16, 26, 7),  -- celery
(130, 400.00, NULL, 16, 155, 1),  -- crushed tomatoes
(131, 100.00, NULL, 16, 145, 3),  -- red wine
(132, 50.00, NULL, 16, 14, 1),  -- Molluscs
(133, 50.00, NULL, 16, 15, 1),  -- flour
(134, 500.00, NULL, 16, 16, 3),  -- milk
(135, 1.00, NULL, 16, 97, 9),  -- nutmeg
(136, 100.00, NULL, 16, 73, 1),  -- grated cheese
(137, 2.00, NULL, 16, 7, 6),  -- olive oil
(138, 1.00, NULL, 16, 6, 9),  -- salt
(139, 150.00, 'muy picado', 17, 50, 1),  -- Serrano ham
(140, 80.00, NULL, 17, 14, 1),  -- Molluscs
(141, 90.00, NULL, 17, 15, 1),  -- flour
(142, 750.00, 'templada', 17, 16, 3),  -- milk
(143, 0.50, NULL, 17, 9, 7),  -- onion
(144, 1.00, NULL, 17, 97, 9),  -- nutmeg
(145, 2.00, 'para rebozar', 17, 2, 7),  -- egg
(146, 150.00, NULL, 17, 82, 1),  -- breadcrumbs
(147, 500.00, 'para freír', 17, 125, 3),  -- sunflower oil
(148, 250.00, NULL, 18, 89, 1),  -- white beans
(149, 400.00, NULL, 18, 38, 1),  -- turnip greens
(150, 4.00, NULL, 18, 17, 7),  -- potato
(151, 100.00, NULL, 18, 49, 1),  -- chorizo
(152, 30.00, NULL, 18, 127, 1),  -- lard
(153, 1.00, NULL, 18, 6, 9),  -- salt
(154, 250.00, NULL, 19, 115, 1),  -- almonds
(155, 250.00, NULL, 19, 164, 1),  -- sugar
(156, 5.00, NULL, 19, 2, 7),  -- egg
(157, 1.00, NULL, 19, 13, 7),  -- Lupin
(158, 1.00, NULL, 19, 96, 9),  -- cinnamon
(159, 2.00, NULL, 19, 171, 6),  -- icing sugar
(160, 10.00, NULL, 19, 14, 1),  -- Molluscs
(161, 320.00, NULL, 20, 12, 1),  -- Sulphites
(162, 300.00, NULL, 20, 61, 1),  -- prawns
(163, 400.00, NULL, 20, 62, 1),  -- mussels
(164, 300.00, NULL, 20, 63, 1),  -- squid
(165, 1.00, NULL, 20, 149, 4),  -- fish stock
(166, 2.00, NULL, 20, 10, 7),  -- Mustard
(167, 1.00, NULL, 20, 22, 7),  -- red pepper
(168, 3.00, NULL, 20, 8, 7),  -- garlic
(169, 1.00, NULL, 20, 99, 9),  -- saffron
(170, 1.00, NULL, 20, 93, 5),  -- sweet paprika
(171, 4.00, NULL, 20, 7, 6),  -- olive oil
(172, 1.00, NULL, 20, 13, 7),  -- Lupin
(173, 1.00, NULL, 20, 6, 9),  -- salt
(174, 125.00, NULL, 21, 70, 1),  -- plain yogurt
(175, 250.00, NULL, 21, 164, 1),  -- sugar
(176, 270.00, NULL, 21, 15, 1),  -- flour
(177, 125.00, NULL, 21, 125, 3),  -- sunflower oil
(178, 3.00, NULL, 21, 2, 7),  -- egg
(179, 1.00, NULL, 21, 168, 6),  -- baking powder
(180, 1.00, NULL, 21, 13, 7),  -- Lupin
(181, 200.00, NULL, 22, 90, 1),  -- tofu
(182, 200.00, NULL, 22, 31, 1),  -- broccoli
(183, 1.00, NULL, 22, 22, 7),  -- red pepper
(184, 1.00, NULL, 22, 18, 7),  -- carrot
(185, 150.00, NULL, 22, 28, 1),  -- mushrooms
(186, 3.00, NULL, 22, 151, 6),  -- soy sauce
(187, 1.00, NULL, 22, 126, 6),  -- sesame oil
(188, 10.00, NULL, 22, 102, 1),  -- ginger
(189, 1.00, NULL, 22, 8, 7),  -- garlic
(190, 1.00, NULL, 22, 120, 6),  -- sesame seeds
(191, 1.00, NULL, 23, 10, 2),  -- Mustard
(192, 1.00, NULL, 23, 21, 7),  -- green pepper
(193, 1.00, NULL, 23, 29, 7),  -- cucumber
(194, 1.00, NULL, 23, 8, 7),  -- garlic
(195, 50.00, NULL, 23, 138, 1),  -- bread
(196, 80.00, NULL, 23, 7, 3),  -- olive oil
(197, 2.00, NULL, 23, 100, 6),  -- white wine vinegar
(198, 1.00, NULL, 23, 6, 9),  -- salt
(199, 1.00, 'una barra pequeña', 24, 138, 7),  -- bread
(200, 3.00, NULL, 24, 55, 8),  -- cooked ham
(201, 2.00, NULL, 24, 75, 8),  -- Tetilla cheese
(202, 0.50, NULL, 24, 10, 7),  -- Mustard
(203, 1.00, NULL, 24, 7, 5),  -- olive oil
(204, 200.00, NULL, 25, 166, 1),  -- dark chocolate
(205, 150.00, NULL, 25, 14, 1),  -- Molluscs
(206, 200.00, NULL, 25, 164, 1),  -- sugar
(207, 3.00, NULL, 25, 2, 7),  -- egg
(208, 80.00, NULL, 25, 15, 1),  -- flour
(209, 100.00, NULL, 25, 116, 1),  -- walnuts
(210, 2.00, NULL, 25, 167, 6),  -- cocoa powder
(211, 1.00, NULL, 25, 170, 5),  -- vanilla extract
(212, 1.00, NULL, 26, 48, 2),  -- chicken thighs
(213, 800.00, NULL, 26, 17, 1),  -- potato
(214, 1.00, NULL, 26, 9, 7),  -- onion
(215, 6.00, NULL, 26, 8, 7),  -- garlic
(216, 2.00, NULL, 26, 133, 7),  -- rosemary
(217, 150.00, NULL, 26, 144, 3),  -- white wine
(218, 4.00, NULL, 26, 7, 6),  -- olive oil
(219, 1.00, NULL, 26, 13, 7),  -- Lupin
(220, 1.00, NULL, 26, 6, 9),  -- salt
(221, 200.00, NULL, 27, 84, 1),  -- egg noodles
(222, 1.00, NULL, 27, 148, 4),  -- chicken stock
(223, 300.00, NULL, 27, 47, 1),  -- pork loin
(224, 2.00, NULL, 27, 2, 7),  -- egg
(225, 4.00, NULL, 27, 151, 6),  -- soy sauce
(226, 20.00, NULL, 27, 102, 1),  -- ginger
(227, 3.00, NULL, 27, 8, 7),  -- garlic
(228, 2.00, NULL, 27, 36, 7),  -- spring onion
(229, 1.00, NULL, 27, 126, 5),  -- sesame oil
(230, 100.00, 'shiitake if possible', 27, 28, 1),  -- mushrooms
(231, 250.00, NULL, 28, 15, 1),  -- flour
(232, 500.00, NULL, 28, 16, 3),  -- milk
(233, 3.00, NULL, 28, 2, 7),  -- egg
(234, 1.00, NULL, 28, 164, 6),  -- sugar
(235, 20.00, NULL, 28, 127, 1),  -- lard
(236, 1.00, NULL, 28, 6, 9),  -- salt
(237, 400.00, NULL, 29, 87, 1),  -- chickpeas
(238, 150.00, NULL, 29, 40, 1),  -- cherry tomatoes
(239, 0.50, NULL, 29, 29, 7),  -- cucumber
(240, 0.50, NULL, 29, 39, 7),  -- red onion
(241, 60.00, NULL, 29, 76, 1),  -- feta cheese
(242, 50.00, NULL, 29, 160, 1),  -- olives
(243, 2.00, NULL, 29, 7, 6),  -- olive oil
(244, 1.00, NULL, 29, 100, 6),  -- white wine vinegar
(245, 1.00, NULL, 29, 128, 9),  -- oregano
(246, 1.50, NULL, 30, 62, 2),  -- mussels
(247, 1.00, NULL, 30, 9, 7),  -- onion
(248, 2.00, NULL, 30, 8, 7),  -- garlic
(249, 150.00, NULL, 30, 144, 3),  -- white wine
(250, 200.00, NULL, 30, 155, 1),  -- crushed tomatoes
(251, 1.00, NULL, 30, 93, 5),  -- sweet paprika
(252, 1.00, NULL, 30, 15, 6),  -- flour
(253, 1.00, NULL, 30, 130, 9),  -- parsley
(254, 3.00, NULL, 30, 7, 6),  -- olive oil
(255, 1.00, NULL, 30, 129, 7);  -- bay leaf
