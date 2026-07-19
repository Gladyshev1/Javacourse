-- Найти производителей, которые производили бы как ПК, так и ноутбуки со скоростью не менее 750 МГц. Вывести поля: maker
SELECT DISTINCT p1.maker
FROM Product p1
JOIN PC ON PC.model = p1.model AND PC.speed >= 750
WHERE p1.maker IN (
    SELECT p2.maker
    FROM Product p2
    JOIN Laptop ON Laptop.model = p2.model AND Laptop.speed >= 750
);
