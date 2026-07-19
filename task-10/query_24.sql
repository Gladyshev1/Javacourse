-- Перечислить номера моделей любых типов, имеющих самую высокую цену по всей имеющейся в базе данных продукции.
SELECT model, price::numeric AS price FROM PC WHERE price = (
    SELECT MAX(price) FROM (
        SELECT price FROM PC
        UNION ALL SELECT price FROM Laptop
        UNION ALL SELECT price FROM Printer
    ) all_prices
)
UNION
SELECT model, price::numeric AS price FROM Laptop WHERE price = (
    SELECT MAX(price) FROM (
        SELECT price FROM PC
        UNION ALL SELECT price FROM Laptop
        UNION ALL SELECT price FROM Printer
    ) all_prices
)
UNION
SELECT model, price::numeric AS price FROM Printer WHERE price = (
    SELECT MAX(price) FROM (
        SELECT price FROM PC
        UNION ALL SELECT price FROM Laptop
        UNION ALL SELECT price FROM Printer
    ) all_prices
);
