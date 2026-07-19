-- ============================================================
-- Реляционные базы данных — Задание 1
-- DDL + DML: создание схемы "Компьютерный магазин" и наполнение
-- тестовыми данными. СУБД: PostgreSQL.
--
-- Данные подобраны и проверены так, чтобы КАЖДОМУ из 25 запросов
-- Задания 2 соответствовала хотя бы одна запись (проверено прогоном
-- всех 25 запросов на этом наборе данных).
-- ============================================================

-- ============================================
-- 1. УДАЛЕНИЕ СТАРЫХ ТАБЛИЦ
-- ============================================
DROP TABLE IF EXISTS Printer CASCADE;
DROP TABLE IF EXISTS Laptop CASCADE;
DROP TABLE IF EXISTS PC CASCADE;
DROP TABLE IF EXISTS Product CASCADE;

-- ============================================
-- 2. СОЗДАНИЕ ТАБЛИЦ
-- ============================================
CREATE TABLE Product (
    maker   VARCHAR(10) NOT NULL,
    model   VARCHAR(10) PRIMARY KEY,
    type    VARCHAR(10) NOT NULL CHECK (type IN ('PC', 'Laptop', 'Printer'))
);

CREATE TABLE PC (
    code    INT NOT NULL PRIMARY KEY,
    model   VARCHAR(10) NOT NULL REFERENCES Product(model) ON DELETE CASCADE,
    speed   SMALLINT NOT NULL CHECK (speed > 0),
    ram     INTEGER  NOT NULL CHECK (ram > 0),
    hd      REAL     NOT NULL CHECK (hd > 0),
    cd      VARCHAR(10) NOT NULL,
    price   MONEY    NOT NULL CHECK (price > 0::money)
);

CREATE TABLE Laptop (
    code    INT NOT NULL PRIMARY KEY,
    model   VARCHAR(10) NOT NULL REFERENCES Product(model) ON DELETE CASCADE,
    speed   SMALLINT NOT NULL CHECK (speed > 0),
    ram     INTEGER  NOT NULL CHECK (ram > 0),
    hd      REAL     NOT NULL CHECK (hd > 0),
    screen  SMALLINT NOT NULL CHECK (screen > 0),
    price   MONEY    NOT NULL CHECK (price > 0::money)
);

CREATE TABLE Printer (
    code    INT NOT NULL PRIMARY KEY,
    model   VARCHAR(10) NOT NULL REFERENCES Product(model) ON DELETE CASCADE,
    color   CHAR(1)  NOT NULL CHECK (color IN ('y', 'n')),
    type    VARCHAR(10) NOT NULL CHECK (type IN ('Laser', 'Jet', 'Matrix')),
    price   MONEY    NOT NULL CHECK (price > 0::money)
);

CREATE INDEX idx_pc_model      ON PC(model);
CREATE INDEX idx_laptop_model  ON Laptop(model);
CREATE INDEX idx_printer_model ON Printer(model);
CREATE INDEX idx_product_type  ON Product(type);
CREATE INDEX idx_product_maker ON Product(maker);

-- ============================================
-- 3. ЗАПОЛНЕНИЕ PRODUCT
-- ============================================
INSERT INTO Product (maker, model, type) VALUES
-- Производитель A — 4 модели ПК (запрос 20: >=3 моделей ПК), ноутбуки, принтер
('A', '1001', 'PC'),
('A', '1002', 'PC'),
('A', '1003', 'PC'),
('A', '1004', 'PC'),
('A', '1027', 'Printer'),

-- Производитель B — ПК, ноутбук, принтер (запрос 7: все продукты B)
('B', '1005', 'PC'),
('B', '1006', 'PC'),
('B', '1013', 'Laptop'),
('B', '1024', 'Printer'),

-- Производитель C — 3 модели ПК (запрос 20), ноутбук со speed>=750 (запрос 23)
('C', '1007', 'PC'),
('C', '1008', 'PC'),
('C', '1009', 'PC'),
('C', '1014', 'Laptop'),

-- Производитель D — только ПК, без ноутбуков (запрос 8), выпускает принтер (запрос 25)
('D', '1010', 'PC'),
('D', '1011', 'PC'),
('D', '1025', 'Printer'),

-- Производитель E — ПК, несколько ноутбуков, принтеры
('E', '1012', 'PC'),
('E', '1015', 'Laptop'),
('E', '1016', 'Laptop'),
('E', '1017', 'Laptop'),
('E', '1026', 'Printer'),

-- Производитель F — только принтер
('F', '1028', 'Printer');

-- ============================================
-- 4. ЗАПОЛНЕНИЕ PC
-- ============================================
INSERT INTO PC (code, model, speed, ram, hd, cd, price) VALUES
-- Запрос 1: цена < $500
(101, '1001', 500, 64,  5,  '12x', 600.00),
(102, '1002', 700, 128, 10, '24x', 850.00),
(103, '1003', 450, 64,  8,  '24x', 480.00),   -- < $500
(104, '1004', 900, 256, 20, '48x', 1200.00),
(105, '1005', 600, 128, 10, '12x', 550.00),
(106, '1006', 450, 64,  5,  '24x', 400.00),   -- < $500, cd=24x, <$600 (запрос 5)
(107, '1007', 800, 256, 40, '48x', 1500.00),  -- speed>=750 (запрос 23), максимум по всем товарам (запрос 24)
(108, '1008', 750, 128, 10, '24x', 900.00),
(109, '1009', 500, 64,  5,  '12x', 450.00),   -- < $500
(110, '1010', 600, 128, 10, '24x', 700.00),
(111, '1011', 350, 32,  5,  '4x',  300.00),   -- минимальные speed и ram в базе
(112, '1012', 500, 64,  10, '12x', 500.00);

-- ============================================
-- 5. ЗАПОЛНЕНИЕ LAPTOP
-- ============================================
INSERT INTO Laptop (code, model, speed, ram, hd, screen, price) VALUES
(201, '1013', 600, 128, 60,  14, 900.00),
(202, '1014', 800, 256, 120, 15, 1300.00),  -- hd>=100 (запрос 6), speed>=750 (запрос 23), цена>$1000 (запрос 3)
(203, '1015', 500, 64,  40,  13, 700.00),
(204, '1016', 700, 128, 80,  14, 1100.00),  -- цена>$1000 (запрос 3, 12)
(205, '1017', 300, 32,  20,  11, 400.00);   -- speed < минимальной speed ПК (запрос 17)

-- ============================================
-- 6. ЗАПОЛНЕНИЕ PRINTER
-- ============================================
INSERT INTO Printer (code, model, color, type, price) VALUES
(301, '1024', 'y', 'Jet',    200.00),
(302, '1025', 'n', 'Laser',  400.00),  -- самая высокая цена принтера (запрос 10)
(303, '1026', 'y', 'Laser',  350.00),
(304, '1027', 'n', 'Matrix', 150.00),
(305, '1028', 'y', 'Jet',    180.00);  -- самый дешёвый цветной принтер (запрос 18)

-- ============================================
-- 7. ПРОВЕРКА
-- ============================================
SELECT 'Product' AS table_name, COUNT(*) AS rows FROM Product
UNION ALL
SELECT 'PC', COUNT(*) FROM PC
UNION ALL
SELECT 'Laptop', COUNT(*) FROM Laptop
UNION ALL
SELECT 'Printer', COUNT(*) FROM Printer;

-- Проверка внешних ключей (должно быть 0 "сирот")
SELECT 'PC orphans' AS check_name, COUNT(*) AS count
FROM PC WHERE model NOT IN (SELECT model FROM Product)
UNION ALL
SELECT 'Laptop orphans', COUNT(*)
FROM Laptop WHERE model NOT IN (SELECT model FROM Product)
UNION ALL
SELECT 'Printer orphans', COUNT(*)
FROM Printer WHERE model NOT IN (SELECT model FROM Product);
