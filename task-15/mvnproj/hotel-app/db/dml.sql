-- ====================================================================
-- DML: тестовые данные для базы данных "Электронный администратор гостиницы"
--
-- АРХИВНЫЙ файл: приложением больше не используется. Начиная с задания
-- "Версионирование БД" тестовые данные загружаются автоматически Flyway
-- из миграций src/main/resources/db/migration (см. V2__seed_demo_data.sql).
-- ====================================================================

-- Номера
INSERT INTO rooms (number, price, capacity, stars, status) VALUES
    (101, 2500.00, 1, 3, 'FREE'),
    (102, 3200.00, 2, 3, 'OCCUPIED'),
    (201, 4500.00, 2, 4, 'OCCUPIED'),
    (202, 4500.00, 2, 4, 'FREE'),
    (301, 9000.00, 4, 5, 'MAINTENANCE'),
    (302, 7800.00, 3, 5, 'FREE');

-- Услуги
INSERT INTO services (name, price) VALUES
    ('Завтрак в номер', 450.00),
    ('Трансфер из аэропорта', 1500.00),
    ('Уборка номера', 300.00),
    ('Прачечная', 600.00),
    ('SPA-процедуры', 3500.00);

-- Проживания (2 активных, 1 завершённое)
INSERT INTO stays (guest_name, room_number, check_in_date, planned_checkout_date, actual_checkout_date) VALUES
    ('Иванов Иван Иванович', 102, DATE '2026-07-10', DATE '2026-07-20', NULL),
    ('Петрова Мария Сергеевна', 201, DATE '2026-07-15', DATE '2026-07-25', NULL),
    ('Сидоров Алексей Петрович', 101, DATE '2026-06-01', DATE '2026-06-10', DATE '2026-06-09');

-- Использования услуг (ссылаются на id проживаний и услуг, назначенных выше по порядку вставки)
INSERT INTO service_usages (stay_id, service_id, usage_date)
SELECT s.id, sv.id, DATE '2026-07-11'
FROM stays s, services sv
WHERE s.guest_name = 'Иванов Иван Иванович' AND sv.name = 'Завтрак в номер';

INSERT INTO service_usages (stay_id, service_id, usage_date)
SELECT s.id, sv.id, DATE '2026-07-16'
FROM stays s, services sv
WHERE s.guest_name = 'Петрова Мария Сергеевна' AND sv.name = 'Трансфер из аэропорта';

INSERT INTO service_usages (stay_id, service_id, usage_date)
SELECT s.id, sv.id, DATE '2026-07-17'
FROM stays s, services sv
WHERE s.guest_name = 'Петрова Мария Сергеевна' AND sv.name = 'SPA-процедуры';

INSERT INTO service_usages (stay_id, service_id, usage_date)
SELECT s.id, sv.id, DATE '2026-06-05'
FROM stays s, services sv
WHERE s.guest_name = 'Сидоров Алексей Петрович' AND sv.name = 'Уборка номера';

-- Синхронизация счётчиков SERIAL после явной вставки данных
SELECT setval(pg_get_serial_sequence('services', 'id'), COALESCE((SELECT MAX(id) FROM services), 1));
SELECT setval(pg_get_serial_sequence('stays', 'id'), COALESCE((SELECT MAX(id) FROM stays), 1));
SELECT setval(pg_get_serial_sequence('service_usages', 'id'), COALESCE((SELECT MAX(id) FROM service_usages), 1));
