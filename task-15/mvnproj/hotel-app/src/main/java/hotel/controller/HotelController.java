package hotel.controller;

import hotel.config.AppConfig;
import hotel.io.CsvImportExportService;
import hotel.io.ImportResult;
import hotel.io.StatePersistenceService;
import hotel.model.Hotel;
import hotel.model.HotelState;
import hotel.model.PricedItem;
import hotel.model.Room;
import hotel.model.RoomStatus;
import hotel.model.Service;
import hotel.model.ServiceUsage;
import hotel.model.Stay;
import hotel.model.comparator.RoomCapacityComparator;
import hotel.model.comparator.RoomStarsComparator;
import hotel.model.comparator.ServiceUsageDateComparator;
import hotel.model.comparator.ServiceUsagePriceComparator;
import hotel.model.comparator.StayAlphabeticalComparator;
import hotel.model.comparator.StayCheckoutDateComparator;
import hotel.model.criteria.RoomSortCriteria;
import hotel.model.criteria.ServiceUsageSortCriteria;
import hotel.model.criteria.StaySortCriteria;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Controller в MVC: принимает запросы от View, обращается к Model (Hotel),
 * возвращает данные обратно во View. Сам ничего не печатает и не читает ввод -
 * этим занимается View через InputProvider/OutputRenderer.
 *
 * Компонент управляется Spring-контейнером: зависимости внедряются через поля,
 * помеченные {@link Autowired}, слабая связанность между слоями обеспечивается
 * тем, что ни один из компонентов не создаёт своих зависимостей самостоятельно.
 */
@Component
public class HotelController {

    @Autowired
    private Hotel hotel;
    @Autowired
    private CsvImportExportService csvService;
    @Autowired
    private AppConfig appConfig;

    // ---------- Импорт / экспорт (CSV) ----------

    public void exportRooms(String path) {
        csvService.exportRooms(path);
    }
    public ImportResult importRooms(String path) {
        return csvService.importRooms(path);
    }

    public void exportServices(String path) {
        csvService.exportServices(path);
    }
    public ImportResult importServices(String path) {
        return csvService.importServices(path);
    }

    public void exportStays(String path) {
        csvService.exportStays(path);
    }
    public ImportResult importStays(String path) {
        return csvService.importStays(path);
    }

    public void exportServiceUsages(String path) {
        csvService.exportServiceUsages(path);
    }
    public ImportResult importServiceUsages(String path) {
        return csvService.importServiceUsages(path);
    }

    // ---------- Сохранение / восстановление состояния программы ----------

    /** Сохраняет текущее состояние гостиницы в файл. */
    public void saveState(String path) {
        StatePersistenceService.save(path, hotel.exportState());
    }

    /**
     * Пытается восстановить состояние гостиницы из файла.
     * Возвращает {@code true}, если состояние было найдено и восстановлено,
     * {@code false} - если сохранённого состояния ещё нет (например, первый запуск).
     */
    public boolean loadState(String path) {
        HotelState state = StatePersistenceService.load(path);
        if (state == null) {
            return false;
        }
        hotel.importState(state);
        return true;
    }

    // ---------- Конфигурация ----------

    public String describeConfig() {
        return appConfig.describe();
    }

    // ---------- Просмотр ----------

    public List<Room> getAllRooms(RoomSortCriteria criteria) {
        return hotel.getAllRooms(toRoomComparator(criteria));
    }

    public List<Room> getFreeRooms(RoomSortCriteria criteria) {
        return hotel.getFreeRooms(toRoomComparator(criteria));
    }

    public List<Stay> getActiveGuests(StaySortCriteria criteria) {
        return hotel.getActiveGuests(toStayComparator(criteria));
    }

    public long countFreeRooms() {
        return hotel.countFreeRooms();
    }

    public long countGuests() {
        return hotel.countGuests();
    }

    public List<Room> getRoomsFreeByDate(LocalDate date) {
        return hotel.getRoomsFreeByDate(date);
    }

    public Optional<double[]> calculatePayment(int roomNumber) {
        return hotel.calculatePayment(roomNumber);
    }

    public List<Stay> getLastGuestsOfRoom(int roomNumber) {
        return hotel.getLastGuestsOfRoom(roomNumber, appConfig.getRoomHistoryLimit());
    }

    public Optional<List<ServiceUsage>> getGuestServices(int roomNumber, ServiceUsageSortCriteria criteria) {
        return hotel.getGuestServices(roomNumber, toServiceUsageComparator(criteria));
    }

    public List<PricedItem> getAllPrices() {
        return hotel.getAllPrices();
    }

    public Optional<Room> getRoomDetails(int roomNumber) {
        return hotel.getRoomDetails(roomNumber);
    }

    public Optional<Stay> getActiveStayOfRoom(int roomNumber) {
        return hotel.getActiveStayOfRoom(roomNumber);
    }

    public List<Service> getAllServices() {
        return hotel.getAllServices();
    }

    // ---------- Изменяющие операции ----------

    public void addRoom(int number, double price, int capacity, int stars) {
        hotel.addRoom(new Room(number, price, capacity, stars));
    }

    public void addService(String name, double price) {
        hotel.addService(name, price);
    }

    public boolean checkIn(int roomNumber, String guestName, LocalDate checkInDate, LocalDate plannedCheckoutDate) {
        return hotel.checkIn(roomNumber, guestName, checkInDate, plannedCheckoutDate);
    }

    public boolean checkOut(int roomNumber, LocalDate actualCheckoutDate) {
        return hotel.checkOut(roomNumber, actualCheckoutDate);
    }

    public boolean setRoomStatus(int roomNumber, RoomStatus status) {
        return hotel.setRoomStatus(roomNumber, status);
    }

    public boolean changeRoomPrice(int roomNumber, double newPrice) {
        return hotel.changeRoomPrice(roomNumber, newPrice);
    }

    public boolean changeServicePrice(String serviceName, double newPrice) {
        return hotel.changeServicePrice(serviceName, newPrice);
    }

    public boolean addServiceUsageToGuest(int roomNumber, String serviceName, LocalDate date) {
        return hotel.addServiceUsageToGuest(roomNumber, serviceName, date);
    }

    // ---------- Выбор компаратора по критерию (используется вместе с Enum) ----------

    private Comparator<Room> toRoomComparator(RoomSortCriteria criteria) {
        if (criteria == null) {
            return null; // естественный порядок Room.compareTo -> по цене
        }
        return switch (criteria) {
            case PRICE -> null;
            case CAPACITY -> new RoomCapacityComparator();
            case STARS -> new RoomStarsComparator();
        };
    }

    private Comparator<Stay> toStayComparator(StaySortCriteria criteria) {
        if (criteria == null) {
            return null; // по умолчанию - по алфавиту
        }
        return switch (criteria) {
            case ALPHABET -> new StayAlphabeticalComparator();
            case CHECKOUT_DATE -> new StayCheckoutDateComparator();
        };
    }

    private Comparator<ServiceUsage> toServiceUsageComparator(ServiceUsageSortCriteria criteria) {
        if (criteria == null) {
            return null;
        }
        return switch (criteria) {
            case PRICE -> new ServiceUsagePriceComparator();
            case DATE -> new ServiceUsageDateComparator();
        };
    }
}
