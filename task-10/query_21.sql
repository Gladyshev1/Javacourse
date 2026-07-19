-- Найти максимальную цену ПК, выпускаемых каждым производителем. Вывести поля: maker, максимальная цена.
SELECT p.maker, MAX(PC.price::numeric) AS max_price
FROM PC
JOIN Product p ON p.model = PC.model
GROUP BY p.maker;
