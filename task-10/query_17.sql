-- Найти модели ноутбуков, скорость которых меньше скорости любого из ПК. Вывести поля: type, model, speed.
SELECT 'Laptop' AS type, model, speed
FROM Laptop
WHERE speed < (SELECT MIN(speed) FROM PC);
