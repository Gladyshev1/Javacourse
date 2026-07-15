import java.time.LocalDate;

public class Task {
    public static void main(String[] args) {
        Hotel hotel = new Hotel();

        //   Добавление номеров (номер, цена, вместимость, звёзды)  
        hotel.addRoom(new Room(101, 2000, 2, 3));
        hotel.addRoom(new Room(102, 2500, 3, 4));
        hotel.addRoom(new Room(103, 3000, 2, 5));
        hotel.addRoom(new Room(104, 1500, 1, 2));

        //   Добавление услуг  
        hotel.addService(new Service("Завтрак", 500));
        hotel.addService(new Service("Трансфер", 1000));
        hotel.addService(new Service("Спа", 1500));

        System.out.println();
        //   Заселение постояльцев  
        hotel.checkIn(101, "Иванов И.И.", LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 10));
        hotel.checkIn(102, "Петров П.П.", LocalDate.of(2026, 7, 5), LocalDate.of(2026, 7, 8));

        System.out.println();
        //   Использование услуг постояльцами  
        hotel.addServiceUsageToGuest(101, "Завтрак", LocalDate.of(2026, 7, 2));
        hotel.addServiceUsageToGuest(101, "Спа", LocalDate.of(2026, 7, 3));
        hotel.addServiceUsageToGuest(102, "Трансфер", LocalDate.of(2026, 7, 5));

        System.out.println();
        // 1. Список номеров, сортировка по цене (естественный порядок, Comparable)
        hotel.printAllRooms(null);

        System.out.println();
        // Список номеров, сортировка по вместимости (Comparator)
        hotel.printAllRooms(new RoomCapacityComparator());

        System.out.println();
        // Список номеров, сортировка по звёздам (Comparator)
        hotel.printAllRooms(new RoomStarsComparator());

        System.out.println();
        // 2. Свободные номера, сортировка по цене
        hotel.printFreeRooms(null);

        System.out.println();
        // 3. Список постояльцев, по алфавиту
        hotel.printActiveGuests(null);

        System.out.println();
        // Список постояльцев, по дате освобождения номера
        hotel.printActiveGuests(new StayCheckoutDateComparator());

        System.out.println();
        // 4. Общее число свободных номеров
        System.out.println("Свободных номеров: " + hotel.countFreeRooms());

        System.out.println();
        // 5. Общее число постояльцев
        System.out.println("Всего постояльцев: " + hotel.countGuests());

        System.out.println();
        // 6. Номера, которые будут свободны к определённой дате
        hotel.printRoomsFreeByDate(LocalDate.of(2026, 7, 9));

        System.out.println();
        // 7. Сумма оплаты постояльца
        hotel.calculatePayment(101);

        System.out.println();
        // 8. Последние 3 постояльца номера 101
        hotel.printLastGuestsOfRoom(101);

        System.out.println();
        // 9. Услуги постояльца, сортировка по цене
        hotel.printGuestServices(101, new ServiceUsagePriceComparator());

        System.out.println();
        // Услуги постояльца, сортировка по дате
        hotel.printGuestServices(101, new ServiceUsageDateComparator());

        System.out.println();
        // 10. Прайс-лист номеров и услуг
        hotel.printAllPrices();

        System.out.println();
        // 11. Детали отдельного номера
        hotel.printRoomDetails(102);

        System.out.println();
        //   Выселение  
        hotel.checkOut(102, LocalDate.of(2026, 7, 8));

        System.out.println();
        hotel.printRoomDetails(102);

    }
}
