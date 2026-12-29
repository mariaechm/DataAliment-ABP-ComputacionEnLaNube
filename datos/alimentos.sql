-- Catálogo inicial de alimentos de DataAliment (43 alimentos).
--
-- Fuente: U.S. Department of Agriculture, Agricultural Research Service.
-- FoodData Central, base SR Legacy. https://fdc.nal.usda.gov
-- Consultado el 26 de diciembre de 2026.
--
-- Valores: calorías en kcal; proteínas, carbohidratos y grasas en gramos, siempre
-- para la porción base. La porción es de 100 g, con estas excepciones:
--   Leche y jugo: 100 ml. USDA da los datos por peso y se pasaron a volumen con el
--   peso de una taza de 236,588 ml (244 g la leche, 248 g el jugo).
--   Huevo: 1 unidad grande de 50 g. Pan: 1 rebanada de 25 g.
--
-- Se puede ejecutar varias veces: solo agrega los nombres que no existen. No cambia
-- los alimentos ya guardados ni recupera los que el administrador eliminó.
-- La tabla la crea la aplicación, así que debe haber arrancado al menos una vez.

SET NAMES utf8mb4;

INSERT INTO alimento
    (nombre, calorias, proteinas, carbohidratos, grasas, porcion_base, unidad_medida, categoria, eliminado)
SELECT n.nombre, n.calorias, n.proteinas, n.carbohidratos, n.grasas, n.porcion_base, n.unidad_medida, n.categoria, b'0'
FROM (VALUES
    ROW('Banano (guineo)', 89, 1.09, 22.8, 0.33, 100, 'GRAMOS', 'FRUTA'),
    ROW('Manzana con cáscara', 52, 0.26, 13.8, 0.17, 100, 'GRAMOS', 'FRUTA'),
    ROW('Naranja', 47, 0.94, 11.8, 0.12, 100, 'GRAMOS', 'FRUTA'),
    ROW('Papaya', 43, 0.47, 10.8, 0.26, 100, 'GRAMOS', 'FRUTA'),
    ROW('Mora', 43, 1.39, 9.61, 0.49, 100, 'GRAMOS', 'FRUTA'),
    ROW('Maracuyá', 97, 2.2, 23.4, 0.7, 100, 'GRAMOS', 'FRUTA'),
    ROW('Naranjilla (pulpa)', 25, 0.44, 5.9, 0.22, 100, 'GRAMOS', 'FRUTA'),
    ROW('Piña', 50, 0.54, 13.1, 0.12, 100, 'GRAMOS', 'FRUTA'),
    ROW('Aguacate', 160, 2, 8.53, 14.7, 100, 'GRAMOS', 'FRUTA'),
    ROW('Plátano verde cocido', 121, 1.09, 29.2, 0.08, 100, 'GRAMOS', 'FRUTA'),
    ROW('Plátano maduro al horno', 155, 1.52, 41.4, 0.16, 100, 'GRAMOS', 'FRUTA'),
    ROW('Tomate riñón', 18, 0.88, 3.89, 0.2, 100, 'GRAMOS', 'VERDURA'),
    ROW('Cebolla', 40, 1.1, 9.34, 0.1, 100, 'GRAMOS', 'VERDURA'),
    ROW('Zanahoria cruda', 41, 0.93, 9.58, 0.24, 100, 'GRAMOS', 'VERDURA'),
    ROW('Lechuga', 14, 0.9, 2.97, 0.14, 100, 'GRAMOS', 'VERDURA'),
    ROW('Brócoli crudo', 34, 2.82, 6.64, 0.37, 100, 'GRAMOS', 'VERDURA'),
    ROW('Papa cocida sin cáscara', 86, 1.71, 20, 0.1, 100, 'GRAMOS', 'VERDURA'),
    ROW('Yuca cruda', 160, 1.36, 38.1, 0.28, 100, 'GRAMOS', 'VERDURA'),
    ROW('Lentejas cocidas', 116, 9.02, 20.1, 0.38, 100, 'GRAMOS', 'LEGUMBRES'),
    ROW('Fréjol rojo cocido', 127, 8.67, 22.8, 0.5, 100, 'GRAMOS', 'LEGUMBRES'),
    ROW('Habas secas cocidas', 110, 7.6, 19.6, 0.4, 100, 'GRAMOS', 'LEGUMBRES'),
    ROW('Chochos cocidos', 119, 15.6, 9.88, 2.92, 100, 'GRAMOS', 'LEGUMBRES'),
    ROW('Pechuga de pollo asada sin piel', 165, 31, 0, 3.57, 100, 'GRAMOS', 'CARNES'),
    ROW('Carne molida de res asada', 250, 25.9, 0, 15.4, 100, 'GRAMOS', 'CARNES'),
    ROW('Lomo fino de cerdo asado', 201, 29.9, 0, 8.11, 100, 'GRAMOS', 'CARNES'),
    ROW('Leche entera', 62.91, 3.25, 4.95, 3.35, 100, 'MILILITROS', 'LACTEOS'),
    ROW('Yogur natural entero', 61, 3.47, 4.66, 3.25, 100, 'GRAMOS', 'LACTEOS'),
    ROW('Queso fresco', 299, 18.1, 2.98, 23.8, 100, 'GRAMOS', 'LACTEOS'),
    ROW('Arroz blanco cocido', 130, 2.69, 28.2, 0.28, 100, 'GRAMOS', 'CEREAL'),
    ROW('Fideos cocidos', 158, 5.8, 30.9, 0.93, 100, 'GRAMOS', 'CEREAL'),
    ROW('Pan blanco de molde (rebanada de 25 g)', 66.5, 2.21, 12.35, 0.83, 1, 'UNIDAD', 'CEREAL'),
    ROW('Avena cocida en agua', 71, 2.54, 12, 1.52, 100, 'GRAMOS', 'CEREAL'),
    ROW('Quinua cocida', 120, 4.4, 21.3, 1.92, 100, 'GRAMOS', 'CEREAL'),
    ROW('Choclo cocido', 96, 3.41, 21, 1.5, 100, 'GRAMOS', 'CEREAL'),
    ROW('Mote', 72, 1.48, 14.3, 0.88, 100, 'GRAMOS', 'CEREAL'),
    ROW('Aceite de girasol', 884, 0, 0, 100, 100, 'GRAMOS', 'GRASAS'),
    ROW('Mantequilla con sal', 717, 0.85, 0.06, 81.1, 100, 'GRAMOS', 'GRASAS'),
    ROW('Atún en agua escurrido', 86, 19.4, 0, 0.96, 100, 'GRAMOS', 'PESCADOS'),
    ROW('Tilapia cocida', 128, 26.2, 0, 2.65, 100, 'GRAMOS', 'PESCADOS'),
    ROW('Camarón cocido', 99, 24, 0.2, 0.28, 100, 'GRAMOS', 'PESCADOS'),
    ROW('Huevo duro (50 g)', 77.5, 6.3, 0.56, 5.3, 1, 'UNIDAD', 'OTROS'),
    ROW('Azúcar blanca', 387, 0, 100, 0, 100, 'GRAMOS', 'OTROS'),
    ROW('Jugo de naranja natural', 47.17, 0.73, 10.9, 0.21, 100, 'MILILITROS', 'OTROS')
) AS n (nombre, calorias, proteinas, carbohidratos, grasas, porcion_base, unidad_medida, categoria)
WHERE NOT EXISTS (
    SELECT 1 FROM alimento a
    WHERE a.nombre COLLATE utf8mb4_0900_ai_ci = n.nombre COLLATE utf8mb4_0900_ai_ci
);

-- Registro de FoodData Central usado para cada alimento (número FDC y nombre original).
-- El mote usa el dato de maíz pelado en conserva, el más cercano que tiene USDA.
--   Banano (guineo): 173944, Bananas, raw
--   Manzana con cáscara: 171688, Apples, raw, with skin (Includes foods for USDA's Food Distribution Program)
--   Naranja: 169097, Oranges, raw, all commercial varieties
--   Papaya: 169926, Papayas, raw
--   Mora: 173946, Blackberries, raw
--   Maracuyá: 169108, Passion-fruit, (granadilla), purple, raw
--   Naranjilla (pulpa): 167790, Naranjilla (lulo) pulp, frozen, unsweetened
--   Piña: 169124, Pineapple, raw, all varieties
--   Aguacate: 171705, Avocados, raw, all commercial varieties
--   Plátano verde cocido: 168216, Plantains, green, boiled
--   Plátano maduro al horno: 169131, Plantains, yellow, baked
--   Tomate riñón: 170457, Tomatoes, red, ripe, raw, year round average
--   Cebolla: 170000, Onions, raw
--   Zanahoria cruda: 170393, Carrots, raw
--   Lechuga: 169248, Lettuce, iceberg (includes crisphead types), raw
--   Brócoli crudo: 170379, Broccoli, raw
--   Papa cocida sin cáscara: 170440, Potatoes, boiled, cooked without skin, flesh, without salt
--   Yuca cruda: 169985, Cassava, raw
--   Lentejas cocidas: 172421, Lentils, mature seeds, cooked, boiled, without salt
--   Fréjol rojo cocido: 175194, Beans, kidney, red, mature seeds, cooked, boiled, without salt
--   Habas secas cocidas: 173753, Broadbeans (fava beans), mature seeds, cooked, boiled, without salt
--   Chochos cocidos: 172424, Lupins, mature seeds, cooked, boiled, without salt
--   Pechuga de pollo asada sin piel: 171477, Chicken, broilers or fryers, breast, meat only, cooked, roasted
--   Carne molida de res asada: 174032, Beef, ground, 85% lean meat / 15% fat, patty, cooked, broiled
--   Lomo fino de cerdo asado: 167904, Pork, fresh, loin, tenderloin, separable lean and fat, cooked, broiled
--   Leche entera: 171265, Milk, whole, 3.25% milkfat, with added vitamin D
--   Yogur natural entero: 171284, Yogurt, plain, whole milk
--   Queso fresco: 172223, Cheese, fresh, queso fresco
--   Arroz blanco cocido: 169757, Rice, white, long-grain, regular, unenriched, cooked without salt
--   Fideos cocidos: 169737, Pasta, cooked, enriched, without added salt
--   Pan blanco de molde (rebanada de 25 g): 174924, Bread, white, commercially prepared (includes soft bread crumbs)
--   Avena cocida en agua: 173905, Cereals, oats, regular and quick, unenriched, cooked with water (includes boiling and microwaving), without salt
--   Quinua cocida: 168917, Quinoa, cooked
--   Choclo cocido: 169999, Corn, sweet, yellow, cooked, boiled, drained, without salt
--   Mote: 169701, Hominy, canned, white
--   Aceite de girasol: 171025, Oil, sunflower, linoleic, (approx. 65%)
--   Mantequilla con sal: 173410, Butter, salted
--   Atún en agua escurrido: 173709, Fish, tuna, light, canned in water, drained solids (Includes foods for USDA's Food Distribution Program)
--   Tilapia cocida: 175177, Fish, tilapia, cooked, dry heat
--   Camarón cocido: 175180, Crustaceans, shrimp, cooked
--   Huevo duro (50 g): 173424, Egg, whole, cooked, hard-boiled
--   Azúcar blanca: 169655, Sugars, granulated
--   Jugo de naranja natural: 169098, Orange juice, raw (Includes foods for USDA's Food Distribution Program)
