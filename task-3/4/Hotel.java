import java.util.ArrayList;
import java.util.List;

public class Hotel {
    private final List<Room> rooms = new ArrayList<>();
    private final List<Service> services = new ArrayList<>();

    // --- Добавление номера/услуги ---

    public void addRoom(Room room) {
        rooms.add(room);
        System.out.println("Добавлен новый номер: " + room);
    }

    public void addService(Service service) {
        services.add(service);
        System.out.println("Добавлена новая услуга: " + service);
    }

    // --- Поселение / выселение ---

    public void checkIn(int roomNumber, String guestName) {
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
        room.setGuestName(guestName);
        System.out.println("Гость '" + guestName + "' заселён в номер " + roomNumber + ".");
    }

    public void checkOut(int roomNumber) {
        Room room = findRoom(roomNumber);
        if (room == null) {
            System.out.println("Ошибка: номер " + roomNumber + " не найден.");
            return;
        }
        if (room.getStatus() != RoomStatus.OCCUPIED) {
            System.out.println("Ошибка: номер " + roomNumber + " не был заселён.");
            return;
        }
        System.out.println("Гость '" + room.getGuestName() + "' выселен из номера " + roomNumber + ".");
        room.setGuestName(null);
        room.setStatus(RoomStatus.FREE);
    }

    // --- Изменение статуса номера ---

    public void setRoomStatus(int roomNumber, RoomStatus status) {
        Room room = findRoom(roomNumber);
        if (room == null) {
            System.out.println("Ошибка: номер " + roomNumber + " не найден.");
            return;
        }
        room.setStatus(status);
        System.out.println("Статус номера " + roomNumber + " изменён на: " + status);
    }

    // --- Изменение цены номера или услуги ---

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

    // --- Вспомогательные методы поиска ---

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

    // --- Вывод состояния гостиницы ---

    public void printStatus() {
        System.out.println("-Номера ");
        for (Room room : rooms) {
            System.out.println(room);
        }
        System.out.println("-Услуги ");
        for (Service service : services) {
            System.out.println(service);
        }
    }
}
