-- Указать производителя и скорость для тех ноутбуков, которые имеют жесткий диск объемом не менее 100 Гбайт.
SELECT p.maker, l.speed
FROM Laptop l
JOIN Product p ON p.model = l.model
WHERE l.hd >= 100;
