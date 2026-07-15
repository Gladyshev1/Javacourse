package hotel.model;

import hotel.model.comparator.PricedItemCategoryPriceComparator;
import hotel.model.comparator.StayAlphabeticalComparator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Модель предметной области (Model в MVC).
 * Не содержит вывода в консоль и не знает о UI - только данные и бизнес-логика.
 * Единственный экземпляр гостиницы в приложении -> паттерн Singleton.
 */
public final class Hotel {

    private static final Hotel INSTANCE = new Hotel();

    private final List<Room> rooms = new ArrayList<>();
    private final List<Service> services = new ArrayList<>();
    private final List<Stay> stayHistory = new ArrayList<>();

    private Hotel() {
    }

    public static Hotel getInstance() {
        return INSTANCE;
    }

    // ============================= Изменяющие операции =============================

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public void addService(Service service) {
        services.add(service);
    }

    public boolean checkIn(int roomNumber, String guestName, LocalDate checkInDate, LocalDate plannedCheckoutDate) {
        Optional<Room> roomOpt = findRoom(roomNumber);
        if (roomOpt.isEmpty() || roomOpt.get().getStatus() != RoomStatus.FREE) {
            return false;
        }
        roomOpt.get().setStatus(RoomStatus.OCCUPIED);
        stayHistory.add(new Stay(guestName, roomNumber, checkInDate, plannedCheckoutDate));
        return true;
    }

    public boolean checkOut(int roomNumber, LocalDate actualCheckoutDate) {
        Optional<Room> roomOpt = findRoom(roomNumber);
        Optional<Stay> stayOpt = findActiveStay(roomNumber);
        if (roomOpt.isEmpty() || stayOpt.isEmpty()) {
            return false;
        }
        stayOpt.get().setActualCheckoutDate(actualCheckoutDate);
        roomOpt.get().setStatus(RoomStatus.FREE);
        return true;
    }

    public boolean setRoomStatus(int roomNumber, RoomStatus status) {
        return findRoom(roomNumber).map(room -> {
            room.setStatus(status);
            return true;
        }).orElse(false);
    }

    public boolean changeRoomPrice(int roomNumber, double newPrice) {
        return findRoom(roomNumber).map(room -> {
            room.setPrice(newPrice);
            return true;
        }).orElse(false);
    }

    public boolean changeServicePrice(String serviceName, double newPrice) {
        return findService(serviceName).map(service -> {
            service.setPrice(newPrice);
            return true;
        }).orElse(false);
    }

    public boolean addServiceUsageToGuest(int roomNumber, String serviceName, LocalDate date) {
        Optional<Stay> stayOpt = findActiveStay(roomNumber);
        Optional<Service> serviceOpt = findService(serviceName);
        if (stayOpt.isEmpty() || serviceOpt.isEmpty()) {
            return false;
        }
        stayOpt.get().addServiceUsage(new ServiceUsage(serviceOpt.get(), date));
        return true;
    }

    // ============================= Чтение / выборки =============================

    public List<Room> getAllRooms(Comparator<Room> comparator) {
        return rooms.stream()
                .sorted(comparator == null ? Comparator.naturalOrder() : comparator)
                .collect(Collectors.toList());
    }

    public List<Room> getFreeRooms(Comparator<Room> comparator) {
        return rooms.stream()
                .filter(r -> r.getStatus() == RoomStatus.FREE)
                .sorted(comparator == null ? Comparator.naturalOrder() : comparator)
                .collect(Collectors.toList());
    }

    public List<Stay> getActiveGuests(Comparator<Stay> comparator) {
        return getActiveStays().stream()
                .sorted(comparator == null ? new StayAlphabeticalComparator() : comparator)
                .collect(Collectors.toList());
    }

    public long countFreeRooms() {
        return rooms.stream().filter(r -> r.getStatus() == RoomStatus.FREE).count();
    }

    public long countGuests() {
        return getActiveStays().size();
    }

    public List<Room> getRoomsFreeByDate(LocalDate date) {
        return rooms.stream()
                .filter(room -> room.getStatus() != RoomStatus.MAINTENANCE)
                .filter(room -> findActiveStay(room.getNumber())
                        .map(stay -> !stay.getPlannedCheckoutDate().isAfter(date))
                        .orElse(true))
                .collect(Collectors.toList());
    }

    /** Возвращает: стоимость проживания, стоимость услуг, итоговую сумму (или пусто, если проживания нет). */
    public Optional<double[]> calculatePayment(int roomNumber) {
        Optional<Room> roomOpt = findRoom(roomNumber);
        Optional<Stay> stayOpt = findActiveStay(roomNumber);
        if (roomOpt.isEmpty() || stayOpt.isEmpty()) {
            return Optional.empty();
        }
        double roomCost = roomOpt.get().getPrice() * stayOpt.get().getNights();
        double servicesCost = stayOpt.get().getServiceUsages().stream()
                .mapToDouble(u -> u.getService().getPrice())
                .sum();
        return Optional.of(new double[]{roomCost, servicesCost, roomCost + servicesCost});
    }

    public List<Stay> getLastGuestsOfRoom(int roomNumber, int limit) {
        return stayHistory.stream()
                .filter(stay -> stay.getRoomNumber() == roomNumber)
                .sorted((s1, s2) -> s2.getCheckInDate().compareTo(s1.getCheckInDate()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public Optional<List<ServiceUsage>> getGuestServices(int roomNumber, Comparator<ServiceUsage> comparator) {
        return findActiveStay(roomNumber).map(stay -> {
            List<ServiceUsage> usages = new ArrayList<>(stay.getServiceUsages());
            if (comparator != null) {
                usages.sort(comparator);
            }
            return usages;
        });
    }

    public List<PricedItem> getAllPrices() {
        List<PricedItem> items = new ArrayList<>();
        rooms.forEach(room -> items.add(new PricedItem("Номер " + room.getNumber(), PriceCategory.ROOM, room.getPrice())));
        services.forEach(service -> items.add(new PricedItem(service.getName(), PriceCategory.SERVICE, service.getPrice())));
        items.sort(new PricedItemCategoryPriceComparator());
        return items;
    }

    public Optional<Room> getRoomDetails(int roomNumber) {
        return findRoom(roomNumber);
    }

    public Optional<Stay> getActiveStayOfRoom(int roomNumber) {
        return findActiveStay(roomNumber);
    }

    // ============================= Вспомогательные методы =============================

    public Optional<Room> findRoom(int roomNumber) {
        return rooms.stream().filter(r -> r.getNumber() == roomNumber).findFirst();
    }

    public Optional<Service> findService(String name) {
        return services.stream().filter(s -> s.getName().equalsIgnoreCase(name)).findFirst();
    }

    public Optional<Stay> findActiveStay(int roomNumber) {
        return stayHistory.stream()
                .filter(s -> s.getRoomNumber() == roomNumber && s.isActive())
                .findFirst();
    }

    private List<Stay> getActiveStays() {
        return stayHistory.stream().filter(Stay::isActive).collect(Collectors.toList());
    }

    public List<Service> getAllServices() {
        return List.copyOf(services);
    }
}
