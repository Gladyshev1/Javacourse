Электронный администратор гостиницы — консольная версия (MVC)
================================================================

Структура пакетов (src/reflectkit/... - самостоятельные модули на Reflection API):
  reflectkit.config           — модуль автоматического конфигурирования:
                         аннотация @ConfigProperty (пакет
                         reflectkit.config.annotation) + класс ConfigInjector,
                         который через Reflection API заполняет ею помеченные
                         поля значениями из property-файла.
  reflectkit.di               — модуль внедрения зависимостей (Dependency
                         Injection): аннотации @Component/@Inject/enum Scope
                         (пакет reflectkit.di.annotation) + DIContainer,
                         который через Reflection API создаёт компоненты и
                         внедряет в них зависимости.
  Оба модуля НЕ зависят ни от одного класса пакета hotel.* — их можно
  переиспользовать в любом другом проекте без изменений. Всё специфичное
  для гостиницы (какие поля конфигурировать, какие классы — компоненты)
  описывается аннотациями непосредственно в классах пакета hotel.*, а сама
  "сборка" объектного графа происходит в одном месте — hotel.Main
  (composition root).

Структура пакетов (src/hotel/...):
  hotel               — Main.java (точка входа, сборка всех слоёв)
  hotel.model         — Model: сущности (Room, Service, Stay, ServiceUsage,
                         PricedItem), enum'ы (RoomStatus, PriceCategory),
                         Hotel (Singleton, вся бизнес-логика, Optional/Stream API,
                         никакого вывода в консоль)
  hotel.model.comparator — реализации Comparator<T> для сортировок
  hotel.model.criteria   — enum'ы критериев сортировки (используются
                         вместо "магических чисел" при выборе сортировки)
  hotel.controller    — Controller: HotelController, посредник между
                         View и Model
  hotel.factory       — абстрактная фабрика UI-компонентов (Abstract Factory):
                         UIComponentFactory, InputProvider, OutputRenderer,
                         ConsoleUIComponentFactory (конкретная реализация)
  hotel.view          — View: ConsoleView (весь консольный интерфейс),
                         MainMenuOption (enum пунктов меню)
  hotel.view.console   — консольные реализации ввода/вывода
                         (ConsoleInputProvider, ConsoleOutputRenderer)
  hotel.exception     — иерархия исключений предметной области:
                         HotelException (базовое), ValidationException
                         (некорректные данные), EntityNotFoundException
                         (сущность для связывания не найдена),
                         ImportExportException (ошибки файлового ввода-вывода
                         и формата CSV)
  hotel.io            — импорт/экспорт данных в формате CSV:
                         CsvUtil (экранирование/разбор строк, чтение/запись
                         файлов), ImportResult (сколько добавлено/обновлено,
                         список построчных ошибок), CsvImportExportService
                         (логика импорта/экспорта для каждой сущности
                         с автоматическим связыванием по ID)

Импорт / экспорт данных (CSV):
  В главном меню добавлен пункт "3. Импорт / экспорт данных (CSV)".
  Доступны экспорт и импорт для всех сущностей:
    - Номера (Room)           id = номер комнаты
    - Услуги (Service)        id генерируется автоматически
    - Проживания (Stay)       id генерируется автоматически, ссылается на номер по id
    - Использования услуг     id генерируется автоматически, ссылается на
      (ServiceUsage)          проживание (stayId) и услугу (serviceId)

  Правила импорта:
    - если в файле встречается ID, совпадающий с уже существующей записью -
      запись ОБНОВЛЯЕТСЯ;
    - если ID новый - запись ДОБАВЛЯЕТСЯ;
    - связи между объектами (проживание -> номер, использование услуги ->
      проживание и услуга) устанавливаются автоматически по указанным в
      CSV идентификаторам; при импорте проживания статус связанного номера
      (свободен/занят) синхронизируется автоматически;
    - ошибка в одной строке файла не прерывает импорт остальных строк:
      "плохие" строки пропускаются, а после завершения импорта выводится
      сводка (сколько добавлено/обновлено) и список всех пропущенных строк
      с описанием причины.

Обработка исключений:
  Все ожидаемые ошибки (некорректные входные данные, отсутствие сущности
  при связывании, проблемы чтения/записи файла) выбрасываются как
  специализированные unchecked-исключения из пакета hotel.exception и
  перехватываются на уровне View (ConsoleView), которая выводит пользователю
  понятное сообщение через output.printError(...), не прерывая работу
  текущего меню. Дополнительно в Main.main и в главном цикле ConsoleView
  есть перехват любых непредвиденных RuntimeException как последний рубеж
  защиты от аварийного завершения программы.

Паттерны проектирования:
  - Singleton         -> hotel.model.Hotel (единственный экземпляр гостиницы),
                          hotel.config.AppConfig
  - Abstract Factory   -> hotel.factory.UIComponentFactory +
                          ConsoleUIComponentFactory (позволяет добавить,
                          например, графический UI, не меняя Controller/View)
  - Dependency Injection -> reflectkit.di.DIContainer + @Component/@Inject:
                          CsvImportExportService, HotelController, ConsoleView
                          не создают своих зависимостей сами и ничего не знают
                          о том, как и где создаются их зависимости - это
                          обеспечивает слабую связанность между слоями
                          приложения. Единственное место, где объекты
                          связываются друг с другом явно - hotel.Main
                          (composition root).
  - MVC                -> модель/представление/контроллер разделены по пакетам,
                          Model ничего не знает о UI, View ничего не знает
                          о структуре хранения данных

Использование Optional: методы поиска в Hotel (findRoom, findService,
findActiveStay, calculatePayment, getGuestServices и т.д.) возвращают
Optional<T> вместо null.

Использование Collection API / Stream API: везде используются
List/ArrayList (никаких массивов, кроме стандартного String[] args),
фильтрация и сортировка списков во многих местах Hotel реализована
через Stream API (filter/map/sorted/collect).

Конфигурирование через аннотации (Reflection API):
  Пакет hotel.config, класс AppConfig (Singleton) хранит настройки в полях,
  помеченных аннотацией @ConfigProperty (reflectkit.config.annotation).
  Заполнение этих полей значениями из файла config.properties выполняет
  НЕ сам AppConfig, а самостоятельный модуль reflectkit.config.ConfigInjector:
  он через Reflection API находит все поля с @ConfigProperty (в т.ч.
  унаследованные) и для каждого поля:
    1) берёт имя файла из атрибута configFileName (по умолчанию -
       config.properties);
    2) берёт имя ключа из атрибута propertyName (по умолчанию -
       "ИМЯ_КЛАССА.ИМЯ_ПОЛЯ");
    3) читает строковое значение и приводит его к типу поля - поддерживаются
       примитивы/обёртки, String, enum, массивы и коллекции (List/Set,
       элементы через запятую в файле; тип элементов - атрибут elementType);
       атрибут type позволяет явно задать целевой тип преобразования.
    4) записывает результат в поле через Field.set(...), даже если оно private.
  Файл config.properties создаётся автоматически со значениями по умолчанию
  и комментариями при первом запуске, если отсутствует.
  Поддерживаемые параметры:
    - room.statusChangeAllowed (true/false) - разрешено ли вручную менять
      статус номера (пункт меню "Действия -> Изменить статус номера").
      При false Hotel.setRoomStatus выбрасывает ValidationException.
    - room.historyLimit (целое число >= 0) - сколько последних записей о
      постояльцах номера показывать в пункте меню "Просмотр -> Последние
      постояльцы номера (история)".
    - room.defaultStatus (FREE/OCCUPIED/MAINTENANCE) - демонстрация поля-enum.
    - app.adminEmails (список через запятую, может быть пустым) -
      демонстрация поля-коллекции (List<String>).
  Некорректные или отсутствующие значения не прерывают запуск - вместо них
  используются значения по умолчанию (заданные прямо при объявлении полей
  AppConfig).
  Текущие значения конфигурации можно посмотреть в самой программе:
  "Просмотр информации -> 12. Текущая конфигурация приложения".

Внедрение зависимостей (Dependency Injection, Reflection API):
  Пакет reflectkit.di содержит переиспользуемый DI-контейнер (DIContainer)
  и аннотации @Component (класс-компонент, атрибут scope: SINGLETON/PROTOTYPE
  - enum Scope) и @Inject (поле, в которое нужно внедрить зависимость).
  Классы hotel.io.CsvImportExportService, hotel.controller.HotelController
  и hotel.view.ConsoleView помечены @Component и объявляют свои зависимости
  через поля с @Inject, НЕ создавая их и не получая через конструктор -
  все конструкторы этих классов пустые (по умолчанию). DIContainer через
  Reflection API создаёт экземпляры (конструктором без параметров) и
  рекурсивно внедряет в поля с @Inject нужные зависимости, кэшируя
  singleton-компоненты и обнаруживая циклические зависимости.
  Единственное место в программе, где объекты явно связываются друг
  с другом - hotel.Main.buildContainer() (composition root): там
  регистрируются готовые экземпляры (Hotel - Singleton, InputProvider/
  OutputRenderer - согласованное семейство от Abstract Factory) и обычные
  компоненты (CsvImportExportService, HotelController, ConsoleView).

Сохранение и восстановление состояния программы (сериализация):
  При запуске программа пытается восстановить ранее сохранённое состояние
  из файла hotel_state.dat (стандартная сериализация Java - Serializable +
  ObjectOutputStream/ObjectInputStream). Если файл не найден (первый
  запуск) - гостиница заполняется демонстрационными данными, как раньше.
  При штатном завершении программы (пункт меню "Выход", а также как
  подстраховка - через shutdown hook при аварийном завершении) текущее
  состояние (номера, услуги, проживания, использования услуг, счётчики
  идентификаторов) сериализуется обратно в hotel_state.dat.
  Реализация:
    - hotel.model.HotelState (Serializable)   - снимок состояния Hotel;
    - Hotel.exportState()/importState(...)    - выгрузка/загрузка снимка
                                                 (сам Hotel - Singleton
                                                 с приватным конструктором
                                                 и напрямую не сериализуется);
    - hotel.io.StatePersistenceService        - запись/чтение файла через
                                                 ObjectOutputStream/ObjectInputStream;
    - Room, Service, Stay, ServiceUsage реализуют Serializable
      (RoomStatus - enum, сериализуем автоматически).

Как открыть в IntelliJ IDEA:
  1. File -> Open -> выбрать папку hotelmvc_package целиком (в ней теперь
     лежит папка .idea - это уже настоящий проект IntelliJ).
  2. IDEA сама подхватит src как Source Root и SDK 17.
     Если в списке SDK нет версии 17 - выбери свой установленный JDK
     через File -> Project Structure -> Project SDK.
  3. Открой src/hotel/Main.java и нажми на зелёный треугольник рядом
     с public class Main (или правой кнопкой по файлу -> Run 'Main.main()').
     Также в списке конфигураций запуска (вверху справа) уже должна быть
     готовая конфигурация "Main".

Как собрать и запустить из командной строки (без IDE):
  Сначала проверьте версию Java:  java -version
  Нужен JDK 17 или новее.

  cd src
  javac --release 17 -d ../out -encoding UTF-8 $(find . -name "*.java")
  cd ..
  java -cp out hotel.Main

Если при сборке в IDE появляется ошибка вида "invalid source release: NN" -
это значит, что в настройках проекта (Project SDK / Language level /
Target bytecode version) указана версия Java, которой нет в установленном
у вас JDK. Исправляется в настройках проекта: File -> Project Structure ->
Project SDK / Language level, выставить значение, соответствующее реально
установленному JDK (смотрите вывод java -version).

================================================================
Слой работы с базой данных (JDBC) - задания "JDBC" 1-4
================================================================

Новые пакеты и файлы:
  db/erd.md                  — ERD-диаграмма БД (rooms, services, stays,
                                service_usages) и описание связей/ограничений
  db/ddl.sql                 — DDL: создание структуры БД (PostgreSQL)
  db/dml.sql                 — DML: тестовые данные
  db/setup_db.sh, setup_db.bat — установка БД и заполнение тестовыми данными
                                одной командой (требуют установленный psql)
  db.properties               — конфигурация JDBC-подключения (URL/логин/пароль/драйвер)
  lib/postgresql-42.7.4.jar   — JDBC-драйвер PostgreSQL (уже добавлен в
                                classpath модуля hotelmvc_package.iml)

  hotel.db.DbConstants        — константы (путь к db.properties, имена ключей)
  hotel.db.ConnectionManager  — Singleton: единственный экземпляр объекта
                                подключения и единственное соединение с БД
  hotel.db.TransactionManager — выполнение нескольких DAO-операций в одной
                                транзакции (commit/rollback над единственным
                                соединением)
  hotel.db.HotelDbFacade      — фасад с составными транзакционными операциями
                                (checkIn, checkOut, addServiceUsageToGuest)

  hotel.exception.DaoException — unchecked-исключение уровня DAO (оборачивает
                                SQLException), встроено в существующую
                                иерархию HotelException

  hotel.dao.GenericDao<T,ID>  — базовый интерфейс CRUD (шаблон Generic DAO)
  hotel.dao.RoomDao / ServiceDao / StayDao / ServiceUsageDao — специализированные
                                интерфейсы DAO для каждой сущности
  hotel.dao.impl.*             — JDBC-реализации (чистый JDBC, PreparedStatement,
                                без ORM); StayDaoImpl и ServiceUsageDaoImpl
                                гидратируют связанные объекты через композицию
                                других DAO

  hotel.JdbcDemoMain           — отдельная демонстрационная точка входа,
                                показывающая CRUD и транзакционные операции
                                (не мешает основному hotel.Main)

Как запустить БД-часть:
  1. Установите PostgreSQL (локально или в контейнере).
  2. Проверьте/поправьте настройки в db.properties (URL, user, password).
  3. Установите структуру и тестовые данные:
       ./db/setup_db.sh hotel_db postgres localhost 5432      (Linux/macOS)
       db\setup_db.bat hotel_db postgres localhost 5432       (Windows)
  4. Добавьте lib/postgresql-42.7.4.jar в classpath (в IntelliJ это уже
     сделано через hotelmvc_package.iml).
  5. Запустите hotel.JdbcDemoMain — выведет список номеров/услуг, создаст
     тестовый номер, выполнит заселение/оказание услуги/выселение в
     транзакциях и удалит тестовые данные.

Соответствие требованиям задания:
  - ООП, DAO-слой, шаблон Generic DAO                -> hotel.dao.*
  - Единственный экземпляр подключения                -> hotel.db.ConnectionManager (Singleton)
  - Обработка ошибок                                   -> hotel.exception.DaoException + понятные сообщения
  - Слабое сцепление                                   -> DAO используются только через интерфейсы
  - Константы вместо литералов                         -> hotel.db.DbConstants, SQL-константы в каждом DAO
  - Конфигурация JDBC в properties                     -> db.properties
  - CRUD в объектно-ориентированном виде                -> методы GenericDao принимают/возвращают объекты
  - Транзакции                                          -> hotel.db.TransactionManager + HotelDbFacade
