package hotel.view;

import hotel.controller.HotelController;
import hotel.exception.HotelException;
import hotel.factory.InputProvider;
import hotel.factory.OutputRenderer;
import hotel.factory.UIComponentFactory;
import hotel.io.ImportResult;
import hotel.model.PricedItem;
import hotel.model.Room;
import hotel.model.RoomStatus;
import hotel.model.ServiceUsage;
import hotel.model.Stay;
import hotel.model.criteria.RoomSortCriteria;
import hotel.model.criteria.ServiceUsageSortCriteria;
import hotel.model.criteria.StaySortCriteria;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * View в MVC: консольный пользовательский интерфейс.
 * Объекты ввода/вывода по-прежнему производятся согласованным семейством
 * через абстрактную фабрику ({@link UIComponentFactory}) в точке сборки
 * приложения ({@code Main}), а связывает их с View уже Spring-контейнер:
 * он внедряет их в поля, помеченные {@link Autowired}. Поэтому View не завязана
 * напрямую ни на System.in/System.out, ни на конкретный способ создания
 * своих зависимостей.
 */
@Component
public class ConsoleView {

    private static final Logger LOGGER = LogManager.getLogger(ConsoleView.class);

    @Autowired
    private HotelController controller;
    @Autowired
    private InputProvider input;
    @Autowired
    private OutputRenderer output;

    /**
     * Выполняет одну команду пользователя (пункт меню), логируя начало и результат
     * её обработки. В лог уровня info пишется сообщение о начале обработки команды
     * и (в случае успеха) сообщение об её успешном завершении; в случае ошибки
     * обработки в лог пишется сообщение уровня error, после чего исключение
     * пробрасывается дальше - его показ пользователю по-прежнему выполняют
     * вызывающие блоки try/catch (см. {@link #run()} и меню-методы ниже).
     */
    private void executeCommand(String commandName, Runnable action) {
        LOGGER.info("Начало обработки команды пользователя: {}", commandName);
        try {
            action.run();
            LOGGER.info("Команда пользователя успешно обработана: {}", commandName);
        } catch (HotelException e) {
            LOGGER.error("Ошибка обработки команды пользователя '{}': {}", commandName, e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            LOGGER.error("Непредвиденная ошибка обработки команды пользователя '{}': {}",
                    commandName, e.getMessage(), e);
            throw e;
        }
    }

    public void run() {
        output.print("Добро пожаловать в электронную систему администратора гостиницы!");
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = input.readInt("Ваш выбор: ");
            MainMenuOption option = MainMenuOption.byCode(choice);
            if (option == null) {
                output.printError("неизвестный пункт меню.");
                continue;
            }
            try {
                switch (option) {
                    case VIEW -> viewMenu();
                    case ACTIONS -> actionsMenu();
                    case IMPORT_EXPORT -> importExportMenu();
                    case EXIT -> running = false;
                }
            } catch (HotelException e) {
                // Ожидаемые ошибки предметной области (валидация, отсутствие сущности,
                // проблемы импорта/экспорта) - сообщаем пользователю понятным текстом.
                output.printError(e.getMessage());
            } catch (RuntimeException e) {
                // Подстраховка от непредвиденных ошибок: не даём приложению упасть,
                // сообщаем о проблеме и продолжаем работу.
                output.printError("непредвиденная ошибка: " + e.getMessage());
            }
        }
        output.print("До свидания!");
    }

    private void printMainMenu() {
        output.printHeader("ГЛАВНОЕ МЕНЮ");
        for (MainMenuOption option : MainMenuOption.values()) {
            output.print(option.getCode() + ". " + option.getTitle());
        }
    }

    // ============================= Просмотр =============================

    private void viewMenu() {
        boolean back = false;
        while (!back) {
            output.printHeader("ПРОСМОТР ИНФОРМАЦИИ");
            output.print(" 1. Список номеров");
            output.print(" 2. Список свободных номеров");
            output.print(" 3. Список постояльцев");
            output.print(" 4. Общее число свободных номеров");
            output.print(" 5. Общее число постояльцев");
            output.print(" 6. Номера, свободные к дате");
            output.print(" 7. Сумма оплаты постояльца");
            output.print(" 8. Последние постояльцы номера (история)");
            output.print(" 9. Услуги постояльца");
            output.print("10. Прайс-лист номеров и услуг");
            output.print("11. Детали номера");
            output.print("12. Текущая конфигурация приложения");
            output.print(" 0. Назад");
            int choice = input.readInt("Ваш выбор: ");
            try {
                switch (choice) {
                    case 1 -> executeCommand("Список номеров", this::showAllRooms);
                    case 2 -> executeCommand("Список свободных номеров", this::showFreeRooms);
                    case 3 -> executeCommand("Список постояльцев", this::showActiveGuests);
                    case 4 -> executeCommand("Общее число свободных номеров",
                            () -> output.print("Свободных номеров: " + controller.countFreeRooms()));
                    case 5 -> executeCommand("Общее число постояльцев",
                            () -> output.print("Всего постояльцев: " + controller.countGuests()));
                    case 6 -> executeCommand("Номера, свободные к дате", this::showRoomsFreeByDate);
                    case 7 -> executeCommand("Сумма оплаты постояльца", this::showPayment);
                    case 8 -> executeCommand("Последние постояльцы номера", this::showLastGuestsOfRoom);
                    case 9 -> executeCommand("Услуги постояльца", this::showGuestServices);
                    case 10 -> executeCommand("Прайс-лист номеров и услуг", this::showAllPrices);
                    case 11 -> executeCommand("Детали номера", this::showRoomDetails);
                    case 12 -> executeCommand("Текущая конфигурация приложения", this::showConfig);
                    case 0 -> back = true;
                    default -> output.printError("неизвестный пункт меню.");
                }
            } catch (HotelException e) {
                output.printError(e.getMessage());
            }
        }
    }

    private void showAllRooms() {
        RoomSortCriteria criteria = chooseRoomSortCriteria();
        List<Room> rooms = controller.getAllRooms(criteria);
        output.printHeader("Список номеров");
        output.printList(rooms);
    }

    private void showFreeRooms() {
        RoomSortCriteria criteria = chooseRoomSortCriteria();
        List<Room> rooms = controller.getFreeRooms(criteria);
        output.printHeader("Свободные номера");
        output.printList(rooms);
    }

    private void showActiveGuests() {
        StaySortCriteria criteria = chooseStaySortCriteria();
        List<Stay> stays = controller.getActiveGuests(criteria);
        output.printHeader("Список постояльцев");
        output.printList(stays);
    }

    private void showRoomsFreeByDate() {
        LocalDate date = input.readDate("Введите дату");
        List<Room> rooms = controller.getRoomsFreeByDate(date);
        output.printHeader("Номера, свободные к " + date);
        output.printList(rooms);
    }

    private void showPayment() {
        int roomNumber = input.readInt("Номер комнаты: ");
        Optional<double[]> result = controller.calculatePayment(roomNumber);
        if (result.isEmpty()) {
            output.printError("активное проживание в номере " + roomNumber + " не найдено.");
            return;
        }
        double[] values = result.get();
        output.print("Проживание: " + values[0] + " руб., услуги: " + values[1]
                + " руб., итого: " + values[2] + " руб.");
    }

    private void showLastGuestsOfRoom() {
        int roomNumber = input.readInt("Номер комнаты: ");
        List<Stay> stays = controller.getLastGuestsOfRoom(roomNumber);
        output.printHeader("Последние постояльцы номера " + roomNumber);
        output.printList(stays);
    }

    private void showGuestServices() {
        int roomNumber = input.readInt("Номер комнаты: ");
        ServiceUsageSortCriteria criteria = chooseServiceUsageSortCriteria();
        Optional<List<ServiceUsage>> result = controller.getGuestServices(roomNumber, criteria);
        if (result.isEmpty()) {
            output.printError("активное проживание в номере " + roomNumber + " не найдено.");
            return;
        }
        output.printHeader("Услуги постояльца номера " + roomNumber);
        output.printList(result.get());
    }

    private void showAllPrices() {
        List<PricedItem> items = controller.getAllPrices();
        output.printHeader("Прайс-лист (по разделу, затем по цене)");
        output.printList(items);
    }

    private void showRoomDetails() {
        int roomNumber = input.readInt("Номер комнаты: ");
        Optional<Room> roomOpt = controller.getRoomDetails(roomNumber);
        if (roomOpt.isEmpty()) {
            output.printError("номер " + roomNumber + " не найден.");
            return;
        }
        output.printHeader("Детали номера " + roomNumber);
        output.print(roomOpt.get().toString());
        Optional<Stay> stayOpt = controller.getActiveStayOfRoom(roomNumber);
        output.print(stayOpt.map(s -> "Текущий постоялец: " + s).orElse("Номер сейчас без постояльца."));
    }

    private void showConfig() {
        output.printHeader("Текущая конфигурация приложения");
        output.print(controller.describeConfig());
    }

    // ============================= Действия =============================

    private void actionsMenu() {
        boolean back = false;
        while (!back) {
            output.printHeader("ДЕЙСТВИЯ");
            output.print("1. Заселить в номер");
            output.print("2. Выселить из номера");
            output.print("3. Изменить статус номера");
            output.print("4. Изменить цену номера");
            output.print("5. Изменить цену услуги");
            output.print("6. Добавить услугу постояльцу");
            output.print("7. Добавить номер");
            output.print("8. Добавить услугу");
            output.print("0. Назад");
            int choice = input.readInt("Ваш выбор: ");
            try {
                switch (choice) {
                    case 1 -> executeCommand("Заселить в номер", this::doCheckIn);
                    case 2 -> executeCommand("Выселить из номера", this::doCheckOut);
                    case 3 -> executeCommand("Изменить статус номера", this::doSetRoomStatus);
                    case 4 -> executeCommand("Изменить цену номера", this::doChangeRoomPrice);
                    case 5 -> executeCommand("Изменить цену услуги", this::doChangeServicePrice);
                    case 6 -> executeCommand("Добавить услугу постояльцу", this::doAddServiceUsage);
                    case 7 -> executeCommand("Добавить номер", this::doAddRoom);
                    case 8 -> executeCommand("Добавить услугу", this::doAddService);
                    case 0 -> back = true;
                    default -> output.printError("неизвестный пункт меню.");
                }
            } catch (HotelException e) {
                output.printError(e.getMessage());
            }
        }
    }

    private void doCheckIn() {
        int roomNumber = input.readInt("Номер комнаты: ");
        String guestName = input.readLine("Имя гостя: ");
        LocalDate checkIn = input.readDate("Дата заселения");
        LocalDate plannedCheckout = input.readDate("Плановая дата выселения");
        boolean ok = controller.checkIn(roomNumber, guestName, checkIn, plannedCheckout);
        output.print(ok ? "Гость успешно заселён." : "Не удалось заселить (номер не найден или занят).");
    }

    private void doCheckOut() {
        int roomNumber = input.readInt("Номер комнаты: ");
        LocalDate date = input.readDate("Дата выселения");
        boolean ok = controller.checkOut(roomNumber, date);
        output.print(ok ? "Гость успешно выселен." : "Не удалось выселить (номер не занят или не найден).");
    }

    private void doSetRoomStatus() {
        int roomNumber = input.readInt("Номер комнаты: ");
        output.print("Выберите статус: 1 - " + RoomStatus.FREE + ", 2 - " + RoomStatus.OCCUPIED
                + ", 3 - " + RoomStatus.MAINTENANCE);
        int code = input.readInt("Ваш выбор: ");
        RoomStatus status = switch (code) {
            case 1 -> RoomStatus.FREE;
            case 2 -> RoomStatus.OCCUPIED;
            case 3 -> RoomStatus.MAINTENANCE;
            default -> null;
        };
        if (status == null) {
            output.printError("неверный статус.");
            return;
        }
        boolean ok = controller.setRoomStatus(roomNumber, status);
        output.print(ok ? "Статус номера изменён." : "Номер не найден.");
    }

    private void doChangeRoomPrice() {
        int roomNumber = input.readInt("Номер комнаты: ");
        double price = input.readDouble("Новая цена: ");
        boolean ok = controller.changeRoomPrice(roomNumber, price);
        output.print(ok ? "Цена номера изменена." : "Номер не найден.");
    }

    private void doChangeServicePrice() {
        String name = input.readLine("Название услуги: ");
        double price = input.readDouble("Новая цена: ");
        boolean ok = controller.changeServicePrice(name, price);
        output.print(ok ? "Цена услуги изменена." : "Услуга не найдена.");
    }

    private void doAddServiceUsage() {
        int roomNumber = input.readInt("Номер комнаты: ");
        String name = input.readLine("Название услуги: ");
        LocalDate date = input.readDate("Дата оказания услуги");
        boolean ok = controller.addServiceUsageToGuest(roomNumber, name, date);
        output.print(ok ? "Услуга добавлена постояльцу." : "Не удалось добавить (номер не заселён или услуга не найдена).");
    }

    private void doAddRoom() {
        int number = input.readInt("Номер комнаты: ");
        double price = input.readDouble("Цена: ");
        int capacity = input.readInt("Вместимость (чел.): ");
        int stars = input.readInt("Количество звёзд: ");
        controller.addRoom(number, price, capacity, stars);
        output.print("Номер добавлен.");
    }

    private void doAddService() {
        String name = input.readLine("Название услуги: ");
        double price = input.readDouble("Цена: ");
        controller.addService(name, price);
        output.print("Услуга добавлена.");
    }

    // ============================= Импорт / экспорт (CSV) =============================

    private void importExportMenu() {
        boolean back = false;
        while (!back) {
            output.printHeader("ИМПОРТ / ЭКСПОРТ ДАННЫХ (CSV)");
            output.print(" 1. Экспорт номеров");
            output.print(" 2. Импорт номеров");
            output.print(" 3. Экспорт услуг");
            output.print(" 4. Импорт услуг");
            output.print(" 5. Экспорт проживаний (постояльцев)");
            output.print(" 6. Импорт проживаний (постояльцев)");
            output.print(" 7. Экспорт использований услуг");
            output.print(" 8. Импорт использований услуг");
            output.print(" 0. Назад");
            int choice = input.readInt("Ваш выбор: ");
            try {
                switch (choice) {
                    case 1 -> executeCommand("Экспорт номеров",
                            () -> exportEntity("номера", controller::exportRooms));
                    case 2 -> executeCommand("Импорт номеров",
                            () -> importEntity("номера", controller::importRooms));
                    case 3 -> executeCommand("Экспорт услуг",
                            () -> exportEntity("услуги", controller::exportServices));
                    case 4 -> executeCommand("Импорт услуг",
                            () -> importEntity("услуги", controller::importServices));
                    case 5 -> executeCommand("Экспорт проживаний",
                            () -> exportEntity("проживания", controller::exportStays));
                    case 6 -> executeCommand("Импорт проживаний",
                            () -> importEntity("проживания", controller::importStays));
                    case 7 -> executeCommand("Экспорт использований услуг",
                            () -> exportEntity("использования услуг", controller::exportServiceUsages));
                    case 8 -> executeCommand("Импорт использований услуг",
                            () -> importEntity("использования услуг", controller::importServiceUsages));
                    case 0 -> back = true;
                    default -> output.printError("неизвестный пункт меню.");
                }
            } catch (HotelException e) {
                output.printError(e.getMessage());
            }
        }
    }

    private void exportEntity(String label, java.util.function.Consumer<String> exportAction) {
        String path = input.readLine("Путь к CSV-файлу для экспорта (" + label + "): ");
        exportAction.accept(path);
        output.print("Экспорт (" + label + ") успешно завершён: " + path);
    }

    private void importEntity(String label, java.util.function.Function<String, ImportResult> importAction) {
        String path = input.readLine("Путь к CSV-файлу для импорта (" + label + "): ");
        ImportResult result = importAction.apply(path);
        output.print("Импорт (" + label + ") завершён. " + result.summary());
        if (result.hasErrors()) {
            output.printHeader("Строки, пропущенные из-за ошибок");
            output.printList(result.getErrors());
        }
    }

    // ============================= Выбор критерия сортировки =============================

    private RoomSortCriteria chooseRoomSortCriteria() {
        output.print("Сортировка: 0 - без выбора (по цене), 1 - " + RoomSortCriteria.PRICE.getLabel()
                + ", 2 - " + RoomSortCriteria.CAPACITY.getLabel() + ", 3 - " + RoomSortCriteria.STARS.getLabel());
        int code = input.readInt("Ваш выбор: ");
        return switch (code) {
            case 2 -> RoomSortCriteria.CAPACITY;
            case 3 -> RoomSortCriteria.STARS;
            default -> RoomSortCriteria.PRICE;
        };
    }

    private StaySortCriteria chooseStaySortCriteria() {
        output.print("Сортировка: 1 - " + StaySortCriteria.ALPHABET.getLabel()
                + ", 2 - " + StaySortCriteria.CHECKOUT_DATE.getLabel());
        int code = input.readInt("Ваш выбор: ");
        return code == 2 ? StaySortCriteria.CHECKOUT_DATE : StaySortCriteria.ALPHABET;
    }

    private ServiceUsageSortCriteria chooseServiceUsageSortCriteria() {
        output.print("Сортировка: 1 - " + ServiceUsageSortCriteria.PRICE.getLabel()
                + ", 2 - " + ServiceUsageSortCriteria.DATE.getLabel());
        int code = input.readInt("Ваш выбор: ");
        return code == 2 ? ServiceUsageSortCriteria.DATE : ServiceUsageSortCriteria.PRICE;
    }
}
