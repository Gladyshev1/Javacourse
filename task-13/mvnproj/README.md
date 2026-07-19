# Электронный администратор гостиницы — JPA и Hibernate

## Задание 1 (сложность 10)

Добавить в проект реализацию работы с БД с помощью JPA и Hibernate. Для
реализации конкретных запросов можно самостоятельно выбирать, использовать
методы и классы JPA или Hibernate, а также самостоятельно выбирать, как
именно формируются запросы (HQL, JPQL или Criteria API).

**Требования к выполнению задания:**

* Приложение должно соответствовать принципам ООП, сильной связности и
  слабой связанности;
* В приложении должны быть применены паттерны MVC и DAO;
* В приложении должна присутствовать качественная обработка ошибок, ошибки
  должны логироваться в файл;
* Операции создания, обновления и удаления из базы должны вестись внутри
  транзакций, работа с ними должна быть качественно обработана;
* Приложение должно быть загружено в Git в отдельную ветку со всеми
  конфигурационными файлами, скриптами создания БД и её заполнения;
* Вся работа с зависимостями должна вестись с помощью Maven.

## Структура проекта

```
hotelmvc-parent/                          <- родительский (реакторный) POM
├── pom.xml
├── reflectkit/                           <- модуль-библиотека (DI-контейнер)
└── hotel-app/                            <- модуль приложения
    ├── pom.xml
    ├── config.properties
    ├── db.properties                     <- настройки JDBC-подключения к PostgreSQL
    ├── db/                                <- DDL/DML-скрипты создания и заполнения БД
    │   ├── ddl.sql
    │   ├── dml.sql
    │   ├── setup_db.sh
    │   └── setup_db.bat
    └── src/main/
        ├── java/hotel/
        │   ├── entity/                   <- JPA-сущности
        │   │   ├── RoomEntity.java
        │   │   ├── ServiceEntity.java
        │   │   ├── StayEntity.java
        │   │   └── ServiceUsageEntity.java
        │   ├── jpa/                      <- инфраструктура JPA/Hibernate
        │   │   ├── JpaUtil.java
        │   │   └── JpaTransactionManager.java
        │   ├── dao/                      <- интерфейсы DAO (паттерн DAO)
        │   ├── dao/impl/*JpaImpl.java    <- JPA/Hibernate-реализации DAO
        │   ├── db/HotelJpaFacade.java    <- составные транзакционные операции
        │   ├── JpaDemoMain.java          <- демонстрационная точка входа
        │   └── controller/HotelController.java  <- паттерн MVC (Controller)
        └── resources/
            ├── log4j2.xml                <- логирование ошибок в файл
            └── META-INF/persistence.xml  <- конфигурация persistence unit-а
```

## Реализация

**JPA-сущности** (`hotel.entity`) — `RoomEntity`, `ServiceEntity`,
`StayEntity`, `ServiceUsageEntity` отображают таблицы БД (`db/ddl.sql`).
`StayEntity` и `ServiceUsageEntity` связаны отношением
`@OneToMany`/`@ManyToOne` (одно проживание — несколько использований
услуг), `ServiceUsageEntity` также ссылается на `ServiceEntity`. Наружу
(в контроллер, представление) сущности никогда не "утекают" — каждая умеет
конвертироваться в объект предметной области (`toDomain()`) и обратно
(`fromDomain(...)`), что обеспечивает слабую связанность между слоем
хранения и остальным приложением.

**Инфраструктура JPA/Hibernate** (`hotel.jpa`):

* `JpaUtil` — Singleton над `EntityManagerFactory`, читает конфигурацию из
  `META-INF/persistence.xml`;
* `JpaTransactionManager` — обеспечивает выполнение операций в транзакции
  Hibernate. Транзакции реентерабельны: вложенный вызов (например,
  DAO-метод, вызываемый из составной операции фасада) участвует в той же
  транзакции, что и внешний вызов, а не открывает новую. Любые ошибки
  единообразно оборачиваются в `hotel.exception.DaoException` и логируются
  через Log4j2 в файл `logs/hotel-app.log`, после чего транзакция
  откатывается (rollback).

**DAO-слой** (`hotel.dao` — интерфейсы, `hotel.dao.impl` — реализации) —
паттерн DAO: контроллер и остальное приложение работают с БД только через
интерфейсы (`RoomDao`, `ServiceDao`, `StayDao`, `ServiceUsageDao`), не зная
о Hibernate/JPA. Конкретные запросы реализованы обоими разрешёнными
заданием способами:

* `RoomDaoJpaImpl`, частично `StayDaoJpaImpl` — **Criteria API**;
* `ServiceDaoJpaImpl`, частично `StayDaoJpaImpl` — **JPQL/HQL**.

**Составные транзакционные операции** — `hotel.db.HotelJpaFacade`
(заселение, выселение, добавление услуги гостю) объединяют несколько
DAO-вызовов в одну атомарную транзакцию через `JpaTransactionManager`:
если на любом шаге происходит ошибка, откатываются все изменения.

**MVC** — модель (`hotel.model`), представление (`hotel.view`) и
контроллер (`hotel.controller.HotelController`) не зависят от конкретной
реализации хранения данных: DAO/JPA-слой изолирован через интерфейсы DAO
и фасады (`HotelJpaFacade`), что обеспечивает слабую связанность и
соответствие принципам ООП.

**Обработка ошибок и логирование** — все ошибки слоя хранения (нарушение
целостности, отсутствие записи, ошибки соединения и т.п.) оборачиваются в
`hotel.exception.DaoException`/другие подклассы `HotelException` и
логируются через Log4j2 в файл `logs/hotel-app.log`; наружу они никогда не
"утекают" в виде `SQLException` или внутренних исключений Hibernate.

**Maven** — зависимость на Hibernate (`hibernate-core`) подключена, как и
все остальные зависимости проекта, через `dependencyManagement` в
корневом `pom.xml` и саму зависимость в `hotel-app/pom.xml`.

## Сборка и запуск

Сборка всего проекта из корня:

```bash
mvn clean install
```

Перед запуском необходимо развернуть и заполнить БД (PostgreSQL) скриптом
`db/setup_db.sh` (или `db/setup_db.bat` для Windows), либо вручную
выполнить `db/ddl.sql` и `db/dml.sql`. Настройки подключения — в
`hotel-app/db.properties` и `hotel-app/src/main/resources/META-INF/persistence.xml`
(должны совпадать).

Консольное приложение:

```bash
cd hotel-app
java -jar target/hotel-app-executable.jar
```

Демонстрационная точка входа для JPA/Hibernate-слоя, показывающая CRUD,
составные транзакционные операции и автоматическую подгрузку
Hibernate-связей (`@OneToMany`):

```bash
java -cp target/hotel-app-executable.jar hotel.JpaDemoMain
```