-- Найти пары моделей PC, имеющих одинаковые скорость процессора и RAM.
-- В результате каждая пара указывается только один раз, т.е. (i,j), но не (j,i).
-- Порядок вывода полей: модель с большим номером, модель с меньшим номером, скорость, RAM.
SELECT DISTINCT a.model AS model1, b.model AS model2, a.speed, a.ram
FROM PC a
JOIN PC b ON a.speed = b.speed AND a.ram = b.ram AND a.model > b.model;
