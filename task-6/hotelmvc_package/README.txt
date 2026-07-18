Электронный администратор гостиницы — консольная версия (MVC)
================================================================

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
  - Singleton         -> hotel.model.Hotel (единственный экземпляр гостиницы)
  - Abstract Factory   -> hotel.factory.UIComponentFactory +
                          ConsoleUIComponentFactory (позволяет добавить,
                          например, графический UI, не меняя Controller/View)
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
