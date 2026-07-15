public class Task4 {
    public static void main(String[] args) {
        Hotel hotel = new Hotel();

        // Добавление номеров
        hotel.addRoom(new Room(101, 2000));
        hotel.addRoom(new Room(102, 2500));
        hotel.addRoom(new Room(103, 3000));

        // Добавление услуг
        hotel.addService(new Service("Завтрак", 500));
        hotel.addService(new Service("Трансфер", 1000));

        System.out.println();
        hotel.printStatus();

        System.out.println();
        // Поселение
        hotel.checkIn(101, "Иванов И.И.");
        hotel.checkIn(102, "Петров П.П.");

        // Попытка заселить занятый номер
        hotel.checkIn(101, "Сидоров С.С.");

        System.out.println();
        // Изменение статуса номера на ремонтируемый
        hotel.setRoomStatus(103, RoomStatus.MAINTENANCE);

        System.out.println();
        // Изменение цены номера и услуги
        hotel.changeRoomPrice(102, 2700);
        hotel.changeServicePrice("Завтрак", 600);

        System.out.println();
        // Выселение
        hotel.checkOut(101);

        System.out.println();
        System.out.println("Итоговое состояние гостиницы:");
        hotel.printStatus();
    }
}
