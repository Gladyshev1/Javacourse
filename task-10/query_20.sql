-- Найти производителей, выпускающих по меньшей мере три различных модели ПК. Вывести поля: maker, число моделей.
SELECT p.maker, COUNT(DISTINCT p.model) AS models_count
FROM Product p
WHERE p.type = 'PC'
GROUP BY p.maker
HAVING COUNT(DISTINCT p.model) >= 3;
