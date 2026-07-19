-- Для каждого значения скорости процессора найти среднюю стоимость ПК с такой же скоростью. Вывести поля: скорость, средняя цена.
SELECT speed, AVG(price::numeric) AS avg_price
FROM PC
GROUP BY speed
ORDER BY speed;
