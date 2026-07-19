-- Найти производителей ПК с процессором не менее 450 МГц. Вывести поля: maker.
SELECT DISTINCT p.maker
FROM Product p
JOIN PC ON PC.model = p.model
WHERE PC.speed >= 450;
