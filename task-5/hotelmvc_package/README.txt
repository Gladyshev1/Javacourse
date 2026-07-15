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
