-- Найти производителей самых дешевых цветных принтеров. Вывести поля: maker, price.
SELECT p.maker, pr.price::numeric AS price
FROM Printer pr
JOIN Product p ON p.model = pr.model
WHERE pr.color = 'y'
  AND pr.price = (SELECT MIN(price) FROM Printer WHERE color = 'y');
