-- Consumos de demostración: hoy y los nueve días anteriores para una cuenta de cliente.
-- Son datos inventados para mostrar el sistema. No hace falta cargarlos en producción.
--
-- Antes hay que cargar alimentos.sql. La cuenta se indica al ejecutar, con @correo:
--   mysql --init-command="SET @correo='cliente@ejemplo.com'" ... < datos/consumos_demo.sql
--
-- Se puede ejecutar varias veces: los días que ya tienen alimentos registrados no se
-- tocan. Si se repite otro día, solo completa las fechas que falten.
-- "Hoy" se calcula con la hora de Ecuador (UTC-5).

SET NAMES utf8mb4;

SET @cuenta = (
    SELECT c.id FROM cuenta c JOIN persona p ON p.id = c.persona_id
    WHERE c.email = CONVERT(@correo USING utf8mb4) COLLATE utf8mb4_0900_ai_ci AND p.rol = 'CLIENTE'
);
SET @hoy = DATE(UTC_TIMESTAMP() - INTERVAL 5 HOUR);

START TRANSACTION;

-- Días por llenar, cada uno con un menú distinto
CREATE TEMPORARY TABLE demo_dias (fecha DATE PRIMARY KEY, menu INT NOT NULL);

INSERT INTO demo_dias (fecha, menu)
WITH RECURSIVE dias (n) AS (SELECT 0 UNION ALL SELECT n + 1 FROM dias WHERE n < 9)
SELECT @hoy - INTERVAL n DAY, MOD(DATEDIFF(@hoy - INTERVAL n DAY, '2020-01-01'), 10)
FROM dias
WHERE @cuenta IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM consumo_diario d JOIN registro_consumo r ON r.consumo_diario_id = d.id
      WHERE d.cuenta_id = @cuenta AND d.fecha = @hoy - INTERVAL n DAY
  );

INSERT INTO consumo_diario
    (cuenta_id, fecha, calorias, proteinas, carbohidratos, grasas, total_registros, guardado)
SELECT @cuenta, dd.fecha, 0, 0, 0, 0, 0, b'0'
FROM demo_dias dd
WHERE NOT EXISTS (SELECT 1 FROM consumo_diario d WHERE d.cuenta_id = @cuenta AND d.fecha = dd.fecha);

-- Cantidades en la unidad de cada alimento: gramos, mililitros o unidades
INSERT INTO registro_consumo (cuenta_id, consumo_diario_id, alimento_id, cantidad, horario_alimenticio)
SELECT @cuenta, d.id, a.id, m.cantidad, m.horario
FROM demo_dias dd
JOIN consumo_diario d ON d.cuenta_id = @cuenta AND d.fecha = dd.fecha
JOIN (VALUES
    ROW(0, 1, 'DESAYUNO', 'Leche entera', 250),
    ROW(0, 2, 'DESAYUNO', 'Pan blanco de molde (rebanada de 25 g)', 2),
    ROW(0, 3, 'DESAYUNO', 'Huevo duro (50 g)', 2),
    ROW(0, 4, 'ALMUERZO', 'Arroz blanco cocido', 200),
    ROW(0, 5, 'ALMUERZO', 'Lentejas cocidas', 150),
    ROW(0, 6, 'ALMUERZO', 'Pechuga de pollo asada sin piel', 120),
    ROW(0, 7, 'ALMUERZO', 'Tomate riñón', 80),
    ROW(0, 8, 'ENTRETIEMPOS', 'Banano (guineo)', 120),
    ROW(0, 9, 'CENA', 'Papa cocida sin cáscara', 200),
    ROW(0, 10, 'CENA', 'Atún en agua escurrido', 100),
    ROW(0, 11, 'CENA', 'Aguacate', 60),

    ROW(1, 1, 'DESAYUNO', 'Plátano verde cocido', 200),
    ROW(1, 2, 'DESAYUNO', 'Queso fresco', 50),
    ROW(1, 3, 'DESAYUNO', 'Huevo duro (50 g)', 1),
    ROW(1, 4, 'ALMUERZO', 'Arroz blanco cocido', 200),
    ROW(1, 5, 'ALMUERZO', 'Fréjol rojo cocido', 150),
    ROW(1, 6, 'ALMUERZO', 'Carne molida de res asada', 100),
    ROW(1, 7, 'ALMUERZO', 'Lechuga', 50),
    ROW(1, 8, 'ENTRETIEMPOS', 'Papaya', 200),
    ROW(1, 9, 'CENA', 'Fideos cocidos', 180),
    ROW(1, 10, 'CENA', 'Brócoli crudo', 80),

    ROW(2, 1, 'DESAYUNO', 'Avena cocida en agua', 250),
    ROW(2, 2, 'DESAYUNO', 'Banano (guineo)', 120),
    ROW(2, 3, 'DESAYUNO', 'Azúcar blanca', 10),
    ROW(2, 4, 'ALMUERZO', 'Arroz blanco cocido', 220),
    ROW(2, 5, 'ALMUERZO', 'Tilapia cocida', 150),
    ROW(2, 6, 'ALMUERZO', 'Plátano maduro al horno', 100),
    ROW(2, 7, 'ALMUERZO', 'Cebolla', 40),
    ROW(2, 8, 'ENTRETIEMPOS', 'Yogur natural entero', 200),
    ROW(2, 9, 'ENTRETIEMPOS', 'Mora', 80),
    ROW(2, 10, 'CENA', 'Choclo cocido', 200),
    ROW(2, 11, 'CENA', 'Queso fresco', 60),

    ROW(3, 1, 'DESAYUNO', 'Jugo de naranja natural', 250),
    ROW(3, 2, 'DESAYUNO', 'Pan blanco de molde (rebanada de 25 g)', 2),
    ROW(3, 3, 'DESAYUNO', 'Mantequilla con sal', 10),
    ROW(3, 4, 'DESAYUNO', 'Huevo duro (50 g)', 1),
    ROW(3, 5, 'ALMUERZO', 'Mote', 200),
    ROW(3, 6, 'ALMUERZO', 'Lomo fino de cerdo asado', 150),
    ROW(3, 7, 'ALMUERZO', 'Aguacate', 80),
    ROW(3, 8, 'ALMUERZO', 'Tomate riñón', 60),
    ROW(3, 9, 'ENTRETIEMPOS', 'Manzana con cáscara', 180),
    ROW(3, 10, 'CENA', 'Quinua cocida', 200),
    ROW(3, 11, 'CENA', 'Pechuga de pollo asada sin piel', 100),
    ROW(3, 12, 'CENA', 'Zanahoria cruda', 60),

    ROW(4, 1, 'DESAYUNO', 'Yogur natural entero', 250),
    ROW(4, 2, 'DESAYUNO', 'Piña', 150),
    ROW(4, 3, 'DESAYUNO', 'Pan blanco de molde (rebanada de 25 g)', 2),
    ROW(4, 4, 'ALMUERZO', 'Arroz blanco cocido', 200),
    ROW(4, 5, 'ALMUERZO', 'Camarón cocido', 150),
    ROW(4, 6, 'ALMUERZO', 'Plátano verde cocido', 150),
    ROW(4, 7, 'ALMUERZO', 'Aceite de girasol', 10),
    ROW(4, 8, 'ENTRETIEMPOS', 'Chochos cocidos', 100),
    ROW(4, 9, 'CENA', 'Papa cocida sin cáscara', 200),
    ROW(4, 10, 'CENA', 'Queso fresco', 60),
    ROW(4, 11, 'CENA', 'Lechuga', 60),

    ROW(5, 1, 'DESAYUNO', 'Leche entera', 250),
    ROW(5, 2, 'DESAYUNO', 'Plátano maduro al horno', 150),
    ROW(5, 3, 'DESAYUNO', 'Queso fresco', 40),
    ROW(5, 4, 'ALMUERZO', 'Fideos cocidos', 220),
    ROW(5, 5, 'ALMUERZO', 'Carne molida de res asada', 120),
    ROW(5, 6, 'ALMUERZO', 'Zanahoria cruda', 60),
    ROW(5, 7, 'ENTRETIEMPOS', 'Naranja', 180),
    ROW(5, 8, 'CENA', 'Arroz blanco cocido', 150),
    ROW(5, 9, 'CENA', 'Huevo duro (50 g)', 2),
    ROW(5, 10, 'CENA', 'Tomate riñón', 80),

    ROW(6, 1, 'DESAYUNO', 'Pan blanco de molde (rebanada de 25 g)', 2),
    ROW(6, 2, 'DESAYUNO', 'Aguacate', 80),
    ROW(6, 3, 'DESAYUNO', 'Huevo duro (50 g)', 2),
    ROW(6, 4, 'DESAYUNO', 'Naranjilla (pulpa)', 100),
    ROW(6, 5, 'ALMUERZO', 'Arroz blanco cocido', 200),
    ROW(6, 6, 'ALMUERZO', 'Habas secas cocidas', 150),
    ROW(6, 7, 'ALMUERZO', 'Lomo fino de cerdo asado', 120),
    ROW(6, 8, 'ALMUERZO', 'Cebolla', 40),
    ROW(6, 9, 'ENTRETIEMPOS', 'Banano (guineo)', 120),
    ROW(6, 10, 'CENA', 'Mote', 200),
    ROW(6, 11, 'CENA', 'Atún en agua escurrido', 120),

    ROW(7, 1, 'DESAYUNO', 'Avena cocida en agua', 250),
    ROW(7, 2, 'DESAYUNO', 'Leche entera', 200),
    ROW(7, 3, 'DESAYUNO', 'Manzana con cáscara', 150),
    ROW(7, 4, 'ALMUERZO', 'Quinua cocida', 220),
    ROW(7, 5, 'ALMUERZO', 'Pechuga de pollo asada sin piel', 150),
    ROW(7, 6, 'ALMUERZO', 'Brócoli crudo', 100),
    ROW(7, 7, 'ALMUERZO', 'Aceite de girasol', 10),
    ROW(7, 8, 'ENTRETIEMPOS', 'Yogur natural entero', 200),
    ROW(7, 9, 'CENA', 'Plátano verde cocido', 200),
    ROW(7, 10, 'CENA', 'Queso fresco', 50),

    ROW(8, 1, 'DESAYUNO', 'Huevo duro (50 g)', 2),
    ROW(8, 2, 'DESAYUNO', 'Choclo cocido', 150),
    ROW(8, 3, 'DESAYUNO', 'Jugo de naranja natural', 250),
    ROW(8, 4, 'ALMUERZO', 'Arroz blanco cocido', 220),
    ROW(8, 5, 'ALMUERZO', 'Fréjol rojo cocido', 150),
    ROW(8, 6, 'ALMUERZO', 'Tilapia cocida', 150),
    ROW(8, 7, 'ALMUERZO', 'Lechuga', 50),
    ROW(8, 8, 'ENTRETIEMPOS', 'Maracuyá', 100),
    ROW(8, 9, 'CENA', 'Papa cocida sin cáscara', 200),
    ROW(8, 10, 'CENA', 'Carne molida de res asada', 100),

    ROW(9, 1, 'DESAYUNO', 'Leche entera', 250),
    ROW(9, 2, 'DESAYUNO', 'Pan blanco de molde (rebanada de 25 g)', 3),
    ROW(9, 3, 'DESAYUNO', 'Mantequilla con sal', 10),
    ROW(9, 4, 'ALMUERZO', 'Papa cocida sin cáscara', 250),
    ROW(9, 5, 'ALMUERZO', 'Lentejas cocidas', 200),
    ROW(9, 6, 'ALMUERZO', 'Pechuga de pollo asada sin piel', 120),
    ROW(9, 7, 'ALMUERZO', 'Aguacate', 60),
    ROW(9, 8, 'ENTRETIEMPOS', 'Piña', 200),
    ROW(9, 9, 'CENA', 'Fideos cocidos', 180),
    ROW(9, 10, 'CENA', 'Camarón cocido', 120)
) AS m (menu, orden, horario, alimento, cantidad) ON m.menu = dd.menu
JOIN alimento a ON a.nombre = m.alimento COLLATE utf8mb4_0900_ai_ci AND a.eliminado = b'0'
ORDER BY dd.fecha, m.orden;

-- Totales del día con la misma fórmula de la aplicación: valor / porción base * cantidad
UPDATE consumo_diario d
JOIN demo_dias dd ON dd.fecha = d.fecha
JOIN (
    SELECT r.consumo_diario_id AS id, COUNT(*) AS registros,
           SUM(a.calorias / a.porcion_base * r.cantidad) AS calorias,
           SUM(a.proteinas / a.porcion_base * r.cantidad) AS proteinas,
           SUM(a.carbohidratos / a.porcion_base * r.cantidad) AS carbohidratos,
           SUM(a.grasas / a.porcion_base * r.cantidad) AS grasas
    FROM registro_consumo r JOIN alimento a ON a.id = r.alimento_id
    WHERE r.cuenta_id = @cuenta
    GROUP BY r.consumo_diario_id
) t ON t.id = d.id
SET d.calorias = t.calorias, d.proteinas = t.proteinas, d.carbohidratos = t.carbohidratos,
    d.grasas = t.grasas, d.total_registros = t.registros, d.guardado = b'1'
WHERE d.cuenta_id = @cuenta;

COMMIT;

DROP TEMPORARY TABLE demo_dias;

SELECT IF(@cuenta IS NULL,
          'No se cargó nada: @correo no corresponde a una cuenta de cliente',
          'Consumos de demostración listos') AS resultado;
