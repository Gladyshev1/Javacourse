-- Найти производителей принтеров, которые производят ПК с наименьшим объемом RAM
-- и с самым быстрым процессором среди всех ПК, имеющих наименьший объем RAM. Вывести поля: maker
SELECT DISTINCT p.maker
FROM Product p
JOIN PC ON PC.model = p.model
WHERE p.maker IN (SELECT maker FROM Product WHERE type = 'Printer')
  AND PC.ram = (SELECT MIN(ram) FROM PC)
  AND PC.speed = (
        SELECT MAX(speed) FROM PC WHERE ram = (SELECT MIN(ram) FROM PC)
      );
