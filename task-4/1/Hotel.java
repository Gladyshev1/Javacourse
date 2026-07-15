import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Hotel {
    private final List<Room> rooms = new ArrayList<>();
    private final List<Service> services = new ArrayList<>();
    private final List<Stay> stayHistory = new ArrayList<>(); // вся история проживаний (в т.ч. активные)

    // =====================================================================
    // Уже реализовано ранее: добавление, заселение/выселение, статус, цены
    // =====================================================================

    public void addRoom(Room room) {
        rooms.add(room);
        System.out.println("Добавлен новый номер: " + room);
    }

    public void addService(Service service) {
        services.add(service);
        System.out.println("Добавлена новая услуга: " + service);
    }

    public void checkIn(int roomNumber, String guestName, LocalDate checkInDate, LocalDate plannedCheckoutDate) {
        Room room = findRoom(roomNumber);
        if (room == null) {
            System.out.println("Ошибка: номер " + roomNumber + " не найден.");
            return;
        }
        if (room.getStatus() != RoomStatus.FREE) {
            System.out.println("Ошибка: номер " + roomNumber + " недоступен для заселения (статус: " + room.getStatus() + ").");
            return;
        }
        room.setStatus(RoomStatus.OCCUPIED);
        Stay stay = new Stay(guestName, roomNumber, checkInDate, plannedCheckoutDate);
        stayHistory.add(stay);
        System.out.println("Гость '" + guestName + "' заселён в номер " + roomNumber
                + " с " + checkInDate + " по (план) " + plannedCheckoutDate + ".");
    }

    public void checkOut(int roomNumber, LocalDate actualCheckoutDate) {
        Room room = findRoom(roomNumber);
        if (room == null) {
            System.out.println("Ошибка: номер " + roomNumber + " не найден.");
            return;
        }
        Stay activeStay = findActiveStay(roomNumber);
        if (activeStay == null) {
            System.out.println("Ошибка: номер " + roomNumber + " не был заселён.");
            return;
        }
        activeStay.setActualCheckoutDate(actualCheckoutDate);
        room.setStatus(RoomStatus.FREE);
        System.out.println("Гость '" + activeStay.getGuestName() + "' выселен из номера " + roomNumber
                + " (" + actualCheckoutDate + ").");
    }

    public void setRoomStatus(int roomNumber, RoomStatus status) {
        Room room = findRoom(roomNumber);
        if (room == null) {
            System.out.println("Ошибка: номер " + roomNumber + " не найден.");
            return;
        }
        room.setStatus(status);
        System.out.println("Статус номера " + roomNumber + " изменён на: " + status);
    }

    public void changeRoomPrice(int roomNumber, double newPrice) {
        Room room = findRoom(roomNumber);
        if (room == null) {
            System.out.println("Ошибка: номер " + roomNumber + " не найден.");
            return;
        }
        room.setPrice(newPrice);
        System.out.println("Цена номера " + roomNumber + " изменена на: " + newPrice + " руб.");
    }

    public void changeServicePrice(String serviceName, double newPrice) {
        Service service = findService(serviceName);
        if (service == null) {
            System.out.println("Ошибка: услуга '" + serviceName + "' не найдена.");
            return;
        }
        service.setPrice(newPrice);
        System.out.println("Цена услуги '" + serviceName + "' изменена на: " + newPrice + " руб.");
    }

    // Постоялец пользуется услугой во время проживания
    public void addServiceUsageToGuest(int roomNumber, String serviceName, LocalDate date) {
        Stay activeStay = findActiveStay(roomNumber);
        Service service = findService(serviceName);
        if (activeStay == null || service == null) {
            System.out.println("Ошибка: нельзя добавить услугу (номер не заселён или услуга не найдена).");
            return;
        }
        activeStay.addServiceUsage(new ServiceUsage(service, date));
        System.out.println("Постояльцу '" + activeStay.getGuestName() + "' добавлена услуга '"
                + serviceName + "' (" + date + ").");
    }

    // =====================================================================
    // Новый функционал: просмотр списков с сортировкой
    // =====================================================================

    // 1. Список номеров, сортировка по цене / вместимости / звёздам
    public void printAllRooms(java.util.Comparator<Room> comparator) {
        List<Room> sorted = new ArrayList<>(rooms);
        sortRooms(sorted, comparator);
        System.out.println("--- Список номеров ---");
        sorted.forEach(System.out::println);
    }

    // 2. Список свободных номеров, та же сортировка
    public void printFreeRooms(java.util.Comparator<Room> comparator) {
        List<Room> free = new ArrayList<>();
        for (Room room : rooms) {
            if (room.getStatus() == RoomStatus.FREE) {
                free.add(room);
            }
        }
        sortRooms(free, comparator);
        System.out.println("--- Свободные номера ---");
        free.forEach(System.out::println);
    }

    // comparator == null -> используем естественный порядок (Comparable, по цене)
    private void sortRooms(List<Room> list, java.util.Comparator<Room> comparator) {
        if (comparator == null) {
            Collections.sort(list); // Comparable<Room> -> по цене
        } else {
            list.sort(comparator);
        }
    }

    // 3. Список постояльцев и их номеров, сортировка по алфавиту / дате освобождения
    public void printActiveGuests(java.util.Comparator<Stay> comparator) {
        List<Stay> active = getActiveStays();
        if (comparator == null) {
            active.sort(new StayAlphabeticalComparator());
        } else {
            active.sort(comparator);
        }
        System.out.println("--- Список постояльцев ---");
        active.forEach(System.out::println);
    }

    // 4. Общее число свободных номеров
    public int countFreeRooms() {
        int count = 0;
        for (Room room : rooms) {
            if (room.getStatus() == RoomStatus.FREE) {
                count++;
            }
        }
        return count;
    }

    // 5. Общее число постояльцев
    public int countGuests() {
        return getActiveStays().size();
    }

    // 6. Список номеров, которые будут свободны к определённой дате
    public void printRoomsFreeByDate(LocalDate date) {
        System.out.println("--- Номера, свободные к " + date + " ---");
        for (Room room : rooms) {
            if (room.getStatus() == RoomStatus.MAINTENANCE) {
                continue; // на ремонте - недоступен независимо от даты
            }
            Stay activeStay = findActiveStay(room.getNumber());
            if (activeStay == null || !activeStay.getPlannedCheckoutDate().isAfter(date)) {
                System.out.println(room);
            }
        }
    }

    // 7. Сумма оплаты за номер, которую должен оплатить постоялец
    public double calculatePayment(int roomNumber) {
        Room room = findRoom(roomNumber);
        Stay activeStay = findActiveStay(roomNumber);
        if (room == null || activeStay == null) {
            System.out.println("Ошибка: активное проживание в номере " + roomNumber + " не найдено.");
            return 0;
        }
        double roomCost = room.getPrice() * activeStay.getNights();
        double servicesCost = 0;
        for (ServiceUsage usage : activeStay.getServiceUsages()) {
            servicesCost += usage.getService().getPrice();
        }
        double total = roomCost + servicesCost;
        System.out.println("Оплата постояльца '" + activeStay.getGuestName() + "': проживание = "
                + roomCost + " руб., услуги = " + servicesCost + " руб., итого = " + total + " руб.");
        return total;
    }

    // 8. Последние 3 постояльца номера и даты их пребывания
    public void printLastGuestsOfRoom(int roomNumber) {
        List<Stay> roomHistory = new ArrayList<>();
        for (Stay stay : stayHistory) {
            if (stay.getRoomNumber() == roomNumber) {
                roomHistory.add(stay);
            }
        }
        roomHistory.sort((s1, s2) -> s2.getCheckInDate().compareTo(s1.getCheckInDate())); // по убыванию даты
        System.out.println("--- Последние постояльцы номера " + roomNumber + " ---");
        int limit = Math.min(3, roomHistory.size());
        for (int i = 0; i < limit; i++) {
            System.out.println(roomHistory.get(i));
        }
    }

    // 9. Список услуг постояльца, сортировка по цене / дате
    public void printGuestServices(int roomNumber, java.util.Comparator<ServiceUsage> comparator) {
        Stay activeStay = findActiveStay(roomNumber);
        if (activeStay == null) {
            System.out.println("Ошибка: активное проживание в номере " + roomNumber + " не найдено.");
            return;
        }
        List<ServiceUsage> usages = new ArrayList<>(activeStay.getServiceUsages());
        if (comparator != null) {
            usages.sort(comparator);
        }
        System.out.println("--- Услуги постояльца '" + activeStay.getGuestName() + "' ---");
        usages.forEach(System.out::println);
    }

    // 10. Цены услуг и номеров, сортировка по разделу / цене
    public void printAllPrices() {
        List<PricedItem> items = new ArrayList<>();
        for (Room room : rooms) {
            items.add(new PricedItem("Номер " + room.getNumber(), PriceCategory.ROOM, room.getPrice()));
        }
        for (Service service : services) {
            items.add(new PricedItem(service.getName(), PriceCategory.SERVICE, service.getPrice()));
        }
        items.sort(new PricedItemCategoryPriceComparator());
        System.out.println("--- Прайс-лист (по разделу, затем по цене) ---");
        items.forEach(System.out::println);
    }

    // 11. Детали отдельного номера
    public void printRoomDetails(int roomNumber) {
        Room room = findRoom(roomNumber);
        if (room == null) {
            System.out.println("Ошибка: номер " + roomNumber + " не найден.");
            return;
        }
        System.out.println("--- Детали номера " + roomNumber + " ---");
        System.out.println(room);
        Stay activeStay = findActiveStay(roomNumber);
        if (activeStay != null) {
            System.out.println("Текущий постоялец: " + activeStay);
        } else {
            System.out.println("Номер сейчас без постояльца.");
        }
    }

    // =====================================================================
    // Вспомогательные методы
    // =====================================================================

    private Room findRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.getNumber() == roomNumber) {
                return room;
            }
        }
        return null;
    }

    private Service findService(String name) {
        for (Service service : services) {
            if (service.getName().equalsIgnoreCase(name)) {
                return service;
            }
        }
        return null;
    }

    private Stay findActiveStay(int roomNumber) {
        for (Stay stay : stayHistory) {
            if (stay.getRoomNumber() == roomNumber && stay.isActive()) {
                return stay;
            }
        }
        return null;
    }

    private List<Stay> getActiveStays() {
        List<Stay> active = new ArrayList<>();
        for (Stay stay : stayHistory) {
            if (stay.isActive()) {
                active.add(stay);
            }
        }
        return active;
    }
}
