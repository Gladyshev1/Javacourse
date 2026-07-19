-- Найти номера моделей и цены всех продуктов (любого типа), выпущенных производителем B.
SELECT model, price::numeric AS price FROM PC WHERE model IN (SELECT model FROM Product WHERE maker = 'B')
UNION
SELECT model, price::numeric AS price FROM Laptop WHERE model IN (SELECT model FROM Product WHERE maker = 'B')
UNION
SELECT model, price::numeric AS price FROM Printer WHERE model IN (SELECT model FROM Product WHERE maker = 'B');
