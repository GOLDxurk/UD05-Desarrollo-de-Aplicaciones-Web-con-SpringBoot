-- Datos de ejemplo para probar la aplicación y la API (ejecutar después de schema.sql).
-- Los sueldos son los que calcula SueldoPorCategoriaYAntiguedad: base de la categoría + 5000 € por año.
USE empresa;

INSERT INTO empleados (dni, nombre, sexo, categoria, anyos) VALUES
  ('32000032G', 'Ricardo Milos',  'M', 4, 7),
  ('32000031R', 'Ada Colau',   'F', 8, 3),
  ('11111111H', 'Laura Gonzales',   'F', 10, 10);

INSERT INTO nominas (dni, sueldo) VALUES
  ('32000032G', 145000.00),   -- 110000 + 5000*7
  ('32000031R', 205000.00),   -- 190000 + 5000*3
  ('11111111H', 280000.00);   -- 230000 + 5000*10
