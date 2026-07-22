-- ====================================================================
-- DDL: структура базы данных "Электронный администратор гостиницы"
-- СУБД: PostgreSQL 12+
--
-- АРХИВНЫЙ файл: приложением больше не используется. Начиная с задания
-- "Версионирование БД" структура таблиц создаётся автоматически Flyway
-- из миграций src/main/resources/db/migration (см. V1__create_schema.sql).
-- ====================================================================

DROP TABLE IF EXISTS service_usages CASCADE;
DROP TABLE IF EXISTS stays CASCADE;
DROP TABLE IF EXISTS services CASCADE;
DROP TABLE IF EXISTS rooms CASCADE;

-- Номера гостиницы. Естественный ключ - номер комнаты (как и в объектной модели Room).
CREATE TABLE rooms (
    number     INTEGER        NOT NULL,
    price      NUMERIC(10, 2) NOT NULL,
    capacity   INTEGER        NOT NULL,
    stars      INTEGER        NOT NULL,
    status     VARCHAR(20)    NOT NULL,

    CONSTRAINT pk_rooms PRIMARY KEY (number),
    CONSTRAINT chk_rooms_price CHECK (price > 0),
    CONSTRAINT chk_rooms_capacity CHECK (capacity > 0),
    CONSTRAINT chk_rooms_stars CHECK (stars BETWEEN 1 AND 5),
    CONSTRAINT chk_rooms_status CHECK (status IN ('FREE', 'OCCUPIED', 'MAINTENANCE'))
);

-- Услуги, которые может заказать постоялец.
CREATE TABLE services (
    id     SERIAL         NOT NULL,
    name   VARCHAR(150)   NOT NULL,
    price  NUMERIC(10, 2) NOT NULL,

    CONSTRAINT pk_services PRIMARY KEY (id),
    CONSTRAINT uq_services_name UNIQUE (name),
    CONSTRAINT chk_services_price CHECK (price > 0)
);

-- Проживания постояльцев. Активное проживание - actual_checkout_date IS NULL.
CREATE TABLE stays (
    id                     SERIAL       NOT NULL,
    guest_name             VARCHAR(200) NOT NULL,
    room_number            INTEGER      NOT NULL,
    check_in_date          DATE         NOT NULL,
    planned_checkout_date  DATE         NOT NULL,
    actual_checkout_date   DATE,

    CONSTRAINT pk_stays PRIMARY KEY (id),
    CONSTRAINT fk_stays_room FOREIGN KEY (room_number)
        REFERENCES rooms (number) ON DELETE RESTRICT,
    CONSTRAINT chk_stays_dates CHECK (planned_checkout_date > check_in_date)
);

CREATE INDEX idx_stays_room_number ON stays (room_number);

-- Факты оказания услуги в рамках конкретного проживания.
CREATE TABLE service_usages (
    id          SERIAL  NOT NULL,
    stay_id     INTEGER NOT NULL,
    service_id  INTEGER NOT NULL,
    usage_date  DATE    NOT NULL,

    CONSTRAINT pk_service_usages PRIMARY KEY (id),
    CONSTRAINT fk_service_usages_stay FOREIGN KEY (stay_id)
        REFERENCES stays (id) ON DELETE CASCADE,
    CONSTRAINT fk_service_usages_service FOREIGN KEY (service_id)
        REFERENCES services (id) ON DELETE RESTRICT
);

CREATE INDEX idx_service_usages_stay_id ON service_usages (stay_id);
CREATE INDEX idx_service_usages_service_id ON service_usages (service_id);
