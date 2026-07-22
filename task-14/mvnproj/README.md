# Электронный администратор гостиницы — Spring Core

## Задание 1 (сложность 8)

Заменить свою (текущую) реализацию Dependency Injection на DI с помощью Spring
Framework (модуль `spring-context`).

**Условия выполнения задания:**

* Использовать любой из способов конфигурации бинов;
* Убедиться, что репозитории и сервисы существуют каждый в единственном
  экземпляре;
* Настроить `PropertySourcesPlaceholderConfigurer` для использования
  внедрения параметров в бины из конфигурационных файлов при помощи
  аннотации `@Value`.

## Структура проекта

```
hotelmvc-parent/                          <- родительский (реакторный) POM
├── pom.xml
├── config.properties
├── reflectkit/                           <- модуль-библиотека (Reflection API-утилиты)
│   └── src/main/java/reflectkit/
│       ├── di/                           <- собственный DI-контейнер (историческая реализация,
│       │                                     в hotel-app больше не используется - см. ниже)
│       └── config/                       <- модуль автоконфигурирования по property-файлу
│                                             (историческая реализация, заменена на Spring @Value)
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
        │   ├── config/
        │   │   ├── SpringConfig.java     <- composition root: Java-based конфигурация Spring
        │   │   │                            (@Configuration, @ComponentScan, @Bean)
        │   │   └── AppConfig.java        <- бин с параметрами приложения (@Component, @Value)
        │   ├── model/Hotel.java          <- модель (Singleton), тоже управляется Spring
        │   ├── controller/HotelController.java  <- паттерн MVC (Controller), @Component
        │   ├── view/ConsoleView.java     <- паттерн MVC (View), @Component
        │   ├── io/CsvImportExportService.java    <- сервис импорта/экспорта, @Component
        │   ├── factory/                  <- Abstract Factory для UI-компонентов
        │   │   ├── UIComponentFactory.java
        │   │   ├── ConsoleUIComponentFactory.java
        │   │   ├── InputProvider.java
        │   │   └── OutputRenderer.java
        │   ├── entity/                   <- JPA-сущности (см. задание "JPA и Hibernate" ниже)
        │   ├── jpa/, dao/, dao/impl/, db/, JpaDemoMain.java, JdbcDemoMain.java
        │   └── Main.java                 <- точка входа консольного приложения
        └── resources/
            ├── log4j2.xml                <- логирование ошибок в файл
            └── META-INF/persistence.xml  <- конфигурация persistence unit-а (для JPA-слоя)
```

## Реализация

**Способ конфигурации бинов** — Java-based конфигурация,
`hotel.config.SpringConfig`:

* `@ComponentScan(basePackages = "hotel")` находит все классы, помеченные
  Spring-стереотипом `@Component` — это `AppConfig`, `HotelController`,
  `ConsoleView` и `CsvImportExportService`. Зависимости между ними
  внедряются через поля с аннотацией `@Autowired` (например,
  `HotelController` получает `Hotel`, `CsvImportExportService` и
  `AppConfig`, `ConsoleView` — `HotelController`, `InputProvider` и
  `OutputRenderer`);
* `@Bean`-методы регистрируют объекты, которые не создать простым
  сканированием: модель `Hotel` (паттерн Singleton — `Hotel.getInstance()`
  регистрируется как бин, и Spring всё равно внедряет в неё `AppConfig`
  через `@Autowired`, хоть сам объект и не создаётся сканированием) и
  согласованное семейство UI-компонентов, полученное через паттерн
  Abstract Factory (`UIComponentFactory` → `InputProvider`/`OutputRenderer`).

**Единственный экземпляр (singleton)** — все бины Spring-контекста
(`AppConfig`, `Hotel`, `HotelController`, `ConsoleView`,
`CsvImportExportService`, `InputProvider`, `OutputRenderer`) по умолчанию
имеют scope `singleton`, который гарантирует сам контейнер: при каждом
запросе `context.getBean(...)` или при внедрении через `@Autowired`
возвращается один и тот же объект.

**`PropertySourcesPlaceholderConfigurer` и `@Value`** —
в `SpringConfig` объявлен статический бин
`propertySourcesPlaceholderConfigurer()`, указывающий на файл
`config.properties`. Значения из него подставляются в поля
`hotel.config.AppConfig` через аннотацию `@Value`:

```java
@Value("${room.statusChangeAllowed:true}")
private boolean roomStatusChangeAllowed;

@Value("${room.historyLimit:3}")
private int roomHistoryLimit;

@Value("${room.defaultStatus:FREE}")
private RoomStatus defaultRoomStatus;   // Spring сам конвертирует строку в enum

@Value("${app.adminEmails:}")
private String adminEmailsRaw;          // список через запятую, разбирается в getAdminEmails()
```

Если файла `config.properties` ещё нет (первый запуск), он создаётся
автоматически со значениями по умолчанию и пояснениями к каждому ключу —
это делает статический метод `AppConfig.ensureConfigFileExists()`,
вызываемый из `Main` **до** создания Spring-контекста (файл должен уже
существовать на диске к моменту, когда `PropertySourcesPlaceholderConfigurer`
будет его читать).

**Точка входа** (`hotel.Main`) больше не собирает объектный граф вручную:
вместо этого создаётся `AnnotationConfigApplicationContext(SpringConfig.class)`,
а нужные бины (`HotelController`, `ConsoleView`) запрашиваются у контекста
через `context.getBean(...)`.

**Модуль `reflectkit`** оставлен в реакторе как самостоятельная библиотека
(пакеты `reflectkit.di` и `reflectkit.config` с собственным DI-контейнером
и модулем автоконфигурирования по Reflection API), но `hotel-app` от него
больше не зависит — вся сборка объектного графа и внедрение параметров
теперь выполняется Spring-ом.

## Сборка и запуск

Сборка всего проекта из корня:

```bash
mvn clean install
```

Консольное приложение:

```bash
cd hotel-app
java -jar target/hotel-app-executable.jar
```

---

# Электронный администратор гостиницы — JPA и Hibernate

## Задание 2 (сложность 10)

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

## Сборка и запуск JPA-слоя

Перед запуском необходимо развернуть и заполнить БД (PostgreSQL) скриптом
`db/setup_db.sh` (или `db/setup_db.bat` для Windows), либо вручную
выполнить `db/ddl.sql` и `db/dml.sql`. Настройки подключения — в
`hotel-app/db.properties` и `hotel-app/src/main/resources/META-INF/persistence.xml`
(должны совпадать).

Демонстрационная точка входа для JPA/Hibernate-слоя, показывающая CRUD,
составные транзакционные операции и автоматическую подгрузку
Hibernate-связей (`@OneToMany`):

```bash
java -cp target/hotel-app-executable.jar hotel.JpaDemoMain
```
