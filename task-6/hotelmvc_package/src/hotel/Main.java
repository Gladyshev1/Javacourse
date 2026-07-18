package hotel;

import hotel.controller.HotelController;
import hotel.exception.HotelException;
import hotel.factory.ConsoleUIComponentFactory;
import hotel.factory.UIComponentFactory;
import hotel.view.ConsoleView;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        // Явно задаём UTF-8 для вывода, чтобы кириллица корректно отображалась
        // независимо от локали операционной системы.
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        try {
            HotelController controller = new HotelController();
            seedDemoData(controller);

            UIComponentFactory uiFactory = new ConsoleUIComponentFactory();
            ConsoleView view = new ConsoleView(controller, uiFactory);
            view.run();
        } catch (HotelException e) {
            System.out.println("Критическая ошибка приложения: " + e.getMessage());
        } catch (RuntimeException e) {
            // Последний рубеж защиты: приложение не должно "падать" с трассировкой стека
            // на глазах у пользователя.
            System.out.println("Непредвиденная критическая ошибка: " + e.getMessage());
        }
    }

    /** Немного стартовых данных, чтобы меню не было пустым при первом запуске. */
    private static void seedDemoData(HotelController controller) {
        controller.addRoom(101, 2000, 2, 3);
        controller.addRoom(102, 2500, 3, 4);
        controller.addRoom(103, 3000, 2, 5);
        controller.addRoom(104, 1500, 1, 2);

        controller.addService("Завтрак", 500);
        controller.addService("Трансфер", 1000);
        controller.addService("Спа", 1500);

        controller.checkIn(101, "Иванов И.И.", LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 10));
        controller.addServiceUsageToGuest(101, "Завтрак", LocalDate.of(2026, 7, 2));
    }
}
