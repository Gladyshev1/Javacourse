# ERD базы данных "Электронный администратор гостиницы"

## Сущности и связи

```
+------------------+          +------------------+
|      rooms       |          |     services     |
+------------------+          +------------------+
| PK number (int)  |          | PK id (serial)   |
|    price         |          |    name          |
|    capacity      |          |    price         |
|    stars         |          +------------------+
|    status        |                   ^
+------------------+                   |
        ^                              |
        | 1                            | 1
        |                              |
        | N                            | N
+------------------+          +------------------+
|      stays       |          |  service_usages  |
+------------------+          +------------------+
| PK id (serial)   |<---------| PK id (serial)   |
|    guest_name    |     1  N | FK stay_id       |
| FK room_number   |          | FK service_id    |
|    check_in_date |          |    usage_date    |
|    planned_co_date|         +------------------+
|    actual_co_date|
+------------------+
```

## Описание связей

* `rooms (1) -> (N) stays` — один номер за свою историю принимает много проживаний
  (`stays.room_number` -> `rooms.number`). Обязательная связь (`NOT NULL`), удаление
  номера с проживаниями запрещено (`ON DELETE RESTRICT`).
* `stays (1) -> (N) service_usages` — одному проживанию соответствует много фактов
  оказания услуг (`service_usages.stay_id` -> `stays.id`). При удалении проживания
  удаляются и связанные использования услуг (`ON DELETE CASCADE`).
* `services (1) -> (N) service_usages` — одна услуга может быть оказана много раз
  разным постояльцам (`service_usages.service_id` -> `services.id`). Удаление услуги,
  которая уже где-то использована, запрещено (`ON DELETE RESTRICT`).

## Таблицы

### rooms
| Колонка   | Тип           | Ограничения                              |
|-----------|---------------|-------------------------------------------|
| number    | INTEGER       | PRIMARY KEY (естественный ключ - номер комнаты) |
| price     | NUMERIC(10,2) | NOT NULL, CHECK (price > 0)               |
| capacity  | INTEGER       | NOT NULL, CHECK (capacity > 0)            |
| stars     | INTEGER       | NOT NULL, CHECK (stars BETWEEN 1 AND 5)   |
| status    | VARCHAR(20)   | NOT NULL, CHECK (status IN ('FREE','OCCUPIED','MAINTENANCE')) |

### services
| Колонка | Тип           | Ограничения                    |
|---------|---------------|---------------------------------|
| id      | SERIAL        | PRIMARY KEY                     |
| name    | VARCHAR(150)  | NOT NULL, UNIQUE                |
| price   | NUMERIC(10,2) | NOT NULL, CHECK (price > 0)     |

### stays
| Колонка               | Тип         | Ограничения                                             |
|------------------------|-------------|----------------------------------------------------------|
| id                      | SERIAL      | PRIMARY KEY                                               |
| guest_name              | VARCHAR(200)| NOT NULL                                                   |
| room_number             | INTEGER     | NOT NULL, FK -> rooms(number) ON DELETE RESTRICT           |
| check_in_date           | DATE        | NOT NULL                                                   |
| planned_checkout_date   | DATE        | NOT NULL, CHECK (planned_checkout_date > check_in_date)    |
| actual_checkout_date    | DATE        | NULL (NULL = проживание активно)                           |

### service_usages
| Колонка     | Тип     | Ограничения                                       |
|-------------|---------|-----------------------------------------------------|
| id          | SERIAL  | PRIMARY KEY                                          |
| stay_id     | INTEGER | NOT NULL, FK -> stays(id) ON DELETE CASCADE          |
| service_id  | INTEGER | NOT NULL, FK -> services(id) ON DELETE RESTRICT      |
| usage_date  | DATE    | NOT NULL                                             |
