package hotel.model;

import hotel.config.AppConfig;
import hotel.exception.EntityNotFoundException;
import hotel.exception.ValidationException;
import hotel.model.comparator.PricedItemCategoryPriceComparator;
import hotel.model.comparator.StayAlphabeticalComparator;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Модель предметной области (Model в MVC).
 * Не содержит вывода в консоль и не знает о UI - только данные и бизнес-логика.
 * Единственный экземпляр гостиницы в приложении -> паттерн Singleton.
 */
public final class Hotel {

    private static final Hotel INSTANCE = new Hotel();

    /**
     * Внедряется Spring-контейнером: несмотря на то, что сам объект {@code Hotel}
     * создаётся не сканированием, а фабричным методом {@code SpringConfig.hotel()}
     * (возвращающим {@link #getInstance()}), Spring всё равно обрабатывает поля,
     * помеченные {@link Autowired}, у любого зарегистрированного в контексте бина.
     */
    @Autowired
    private AppConfig appConfig;

    private final List<Room> rooms = new ArrayList<>();
    private final List<Service> services = new ArrayList<>();
    private final List<Stay> stayHistory = new ArrayList<>();

    // Генераторы идентификаторов для сущностей, у которых нет "естественного" уникального
    // ключа (в отличие от Room, где эту роль играет номер комнаты).
    // При импорте, если в CSV встречается ID больше текущего значения счётчика,
    // счётчик поднимается, чтобы не столкнуться с дублями при последующем ручном добавлении.
    private final AtomicInteger serviceIdSeq = new AtomicInteger(1);
    private final AtomicInteger stayIdSeq = new AtomicInteger(1);
    private final AtomicInteger serviceUsageIdSeq = new AtomicInteger(1);

    private Hotel() {
    }

    public static Hotel getInstance() {
        return INSTANCE;
    }

    // ============================= Изменяющие операции =============================

    public void addRoom(Room room) {
        validateRoom(room);
        if (findRoom(room.getNumber()).isPresent()) {
            throw new ValidationException("Номер с идентификатором " + room.getNumber() + " уже существует.");
        }
        rooms.add(room);
    }

    /**
     * Добавляет новый номер или обновляет существующий с совпадающим ID (номером).
     * Используется при импорте из CSV.
     */
    public boolean upsertRoom(Room room) {
        validateRoom(room);
        Optional<Room> existing = findRoom(room.getNumber());
        if (existing.isPresent()) {
            Room r = existing.get();
            r.setPrice(room.getPrice());
            r.setCapacity(room.getCapacity());
            r.setStars(room.getStars());
            r.setStatus(room.getStatus());
            return false; // обновление
        }
        rooms.add(room);
        return true; // добавление
    }

    public Service addService(Service service) {
        validateService(service);
        services.add(service);
        return service;
    }

    /** Создаёт новую услугу с автоматически сгенерированным ID. */
    public Service addService(String name, double price) {
        Service service = new Service(nextServiceId(), name, price);
        return addService(service);
    }

    /**
     * Добавляет новую услугу или обновляет существующую с совпадающим ID.
     * Используется при импорте из CSV.
     */
    public boolean upsertService(Service service) {
        validateService(service);
        Optional<Service> existing = findServiceById(service.getId());
        if (existing.isPresent()) {
            Service s = existing.get();
            s.setName(service.getName());
            s.setPrice(service.getPrice());
            return false;
        }
        bumpServiceIdSeq(service.getId());
        services.add(service);
        return true;
    }

    public boolean checkIn(int roomNumber, String guestName, LocalDate checkInDate, LocalDate plannedCheckoutDate) {
        validateStayDates(checkInDate, plannedCheckoutDate);
        Optional<Room> roomOpt = findRoom(roomNumber);
        if (roomOpt.isEmpty() || roomOpt.get().getStatus() != RoomStatus.FREE) {
            return false;
        }
        roomOpt.get().setStatus(RoomStatus.OCCUPIED);
        stayHistory.add(new Stay(nextStayId(), guestName, roomNumber, checkInDate, plannedCheckoutDate));
        return true;
    }

    /**
     * Добавляет новое проживание или обновляет существующее с совпадающим ID.
     * Автоматически устанавливает связь с номером: если проживание активно,
     * статус номера выставляется "занят"; если проживание завершено и оно
     * было последним активным для этого номера - статус возвращается на "свободен".
     * Используется при импорте из CSV.
     */
    public boolean upsertStay(Stay stay) {
        validateStayDates(stay.getCheckInDate(), stay.getPlannedCheckoutDate());
        Room room = findRoom(stay.getRoomNumber())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Не найден номер с ID " + stay.getRoomNumber() + " для связывания с проживанием #" + stay.getId() + "."));

        Optional<Stay> existing = findStayById(stay.getId());
        boolean created;
        Stay target;
        if (existing.isPresent()) {
            target = existing.get();
            target.setGuestName(stay.getGuestName());
            target.setRoomNumber(stay.getRoomNumber());
            target.setCheckInDate(stay.getCheckInDate());
            target.setPlannedCheckoutDate(stay.getPlannedCheckoutDate());
            target.setActualCheckoutDate(stay.getActualCheckoutDate());
            created = false;
        } else {
            bumpStayIdSeq(stay.getId());
            stayHistory.add(stay);
            target = stay;
            created = true;
        }

        // Автоматическое связывание: синхронизируем статус номера с состоянием проживания.
        if (target.isActive()) {
            room.setStatus(RoomStatus.OCCUPIED);
        } else if (room.getStatus() == RoomStatus.OCCUPIED && findActiveStay(room.getNumber()).isEmpty()) {
            room.setStatus(RoomStatus.FREE);
        }
        return created;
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
        if (!appConfig.isRoomStatusChangeAllowed()) {
            throw new ValidationException("Изменение статуса номера отключено в конфигурации приложения "
                    + "(параметр room.statusChangeAllowed=false).");
        }
        return findRoom(roomNumber).map(room -> {
            room.setStatus(status);
            return true;
        }).orElse(false);
    }

    public boolean changeRoomPrice(int roomNumber, double newPrice) {
        if (newPrice <= 0) {
            throw new ValidationException("Цена номера должна быть положительной.");
        }
        return findRoom(roomNumber).map(room -> {
            room.setPrice(newPrice);
            return true;
        }).orElse(false);
    }

    public boolean changeServicePrice(String serviceName, double newPrice) {
        if (newPrice <= 0) {
            throw new ValidationException("Цена услуги должна быть положительной.");
        }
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
        stayOpt.get().addServiceUsage(new ServiceUsage(nextServiceUsageId(), serviceOpt.get(), date));
        return true;
    }

    /**
     * Добавляет использование услуги (или обновляет существующее с совпадающим ID),
     * автоматически связывая его с проживанием и услугой по их ID.
     * Используется при импорте из CSV.
     */
    public boolean upsertServiceUsage(int usageId, int stayId, int serviceId, LocalDate date) {
        Stay stay = findStayById(stayId)
                .orElseThrow(() -> new EntityNotFoundException("Не найдено проживание с ID " + stayId + " для связывания использования услуги."));
        Service service = findServiceById(serviceId)
                .orElseThrow(() -> new EntityNotFoundException("Не найдена услуга с ID " + serviceId + " для связывания использования услуги."));
        if (date == null) {
            throw new ValidationException("Дата оказания услуги обязательна.");
        }

        Optional<ServiceUsage> existing = findServiceUsageById(usageId);
        if (existing.isPresent()) {
            ServiceUsage usage = existing.get();
            usage.setService(service);
            usage.setDate(date);
            return false;
        }
        bumpServiceUsageIdSeq(usageId);
        stay.addServiceUsage(new ServiceUsage(usageId, service, date));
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

    public Optional<Service> findServiceById(int id) {
        return services.stream().filter(s -> s.getId() == id).findFirst();
    }

    public Optional<Stay> findActiveStay(int roomNumber) {
        return stayHistory.stream()
                .filter(s -> s.getRoomNumber() == roomNumber && s.isActive())
                .findFirst();
    }

    public Optional<Stay> findStayById(int id) {
        return stayHistory.stream().filter(s -> s.getId() == id).findFirst();
    }

    public Optional<ServiceUsage> findServiceUsageById(int id) {
        return stayHistory.stream()
                .flatMap(s -> s.getServiceUsages().stream())
                .filter(u -> u.getId() == id)
                .findFirst();
    }

    private List<Stay> getActiveStays() {
        return stayHistory.stream().filter(Stay::isActive).collect(Collectors.toList());
    }

    public List<Service> getAllServices() {
        return List.copyOf(services);
    }

    public List<Stay> getAllStays() {
        return List.copyOf(stayHistory);
    }

    public List<ServiceUsage> getAllServiceUsages() {
        return stayHistory.stream()
                .flatMap(s -> s.getServiceUsages().stream())
                .collect(Collectors.toList());
    }

    // ============================= Генерация ID и валидация =============================

    public int nextServiceId() {
        return serviceIdSeq.getAndIncrement();
    }

    public int nextStayId() {
        return stayIdSeq.getAndIncrement();
    }

    public int nextServiceUsageId() {
        return serviceUsageIdSeq.getAndIncrement();
    }

    public void bumpServiceIdSeq(int usedId) {
        serviceIdSeq.updateAndGet(current -> Math.max(current, usedId + 1));
    }

    public void bumpStayIdSeq(int usedId) {
        stayIdSeq.updateAndGet(current -> Math.max(current, usedId + 1));
    }

    public void bumpServiceUsageIdSeq(int usedId) {
        serviceUsageIdSeq.updateAndGet(current -> Math.max(current, usedId + 1));
    }

    private void validateRoom(Room room) {
        if (room.getNumber() <= 0) {
            throw new ValidationException("Номер комнаты должен быть положительным числом.");
        }
        if (room.getPrice() <= 0) {
            throw new ValidationException("Цена номера должна быть положительной.");
        }
        if (room.getCapacity() <= 0) {
            throw new ValidationException("Вместимость номера должна быть положительной.");
        }
        if (room.getStars() < 1 || room.getStars() > 5) {
            throw new ValidationException("Количество звёзд должно быть от 1 до 5.");
        }
    }

    private void validateService(Service service) {
        if (service.getName() == null || service.getName().isBlank()) {
            throw new ValidationException("Название услуги не может быть пустым.");
        }
        if (service.getPrice() <= 0) {
            throw new ValidationException("Цена услуги должна быть положительной.");
        }
    }

    // ============================= Сохранение / восстановление состояния =============================

    /**
     * Формирует снимок (снапшот) всего изменяемого состояния гостиницы для сериализации.
     * Используется при сохранении состояния программы в файл.
     */
    public HotelState exportState() {
        return new HotelState(
                new ArrayList<>(rooms),
                new ArrayList<>(services),
                new ArrayList<>(stayHistory),
                serviceIdSeq.get(),
                stayIdSeq.get(),
                serviceUsageIdSeq.get());
    }

    /**
     * Полностью заменяет текущее состояние гостиницы данными из ранее сохранённого снимка.
     * Используется при восстановлении состояния программы при старте.
     */
    public void importState(HotelState state) {
        rooms.clear();
        rooms.addAll(state.getRooms());
        services.clear();
        services.addAll(state.getServices());
        stayHistory.clear();
        stayHistory.addAll(state.getStayHistory());
        serviceIdSeq.set(state.getServiceIdSeq());
        stayIdSeq.set(state.getStayIdSeq());
        serviceUsageIdSeq.set(state.getServiceUsageIdSeq());
    }

    private void validateStayDates(LocalDate checkIn, LocalDate plannedCheckout) {
        if (checkIn == null || plannedCheckout == null) {
            throw new ValidationException("Даты заселения и планового выселения обязательны.");
        }
        if (!plannedCheckout.isAfter(checkIn)) {
            throw new ValidationException("Плановая дата выселения должна быть позже даты заселения.");
        }
    }
}
