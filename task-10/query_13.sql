-- Найти среднюю скорость ПК, выпущенных производителем A.
SELECT AVG(PC.speed) AS avg_speed
FROM PC
JOIN Product p ON p.model = PC.model
WHERE p.maker = 'A';
