package hotel;

import hotel.config.AppConfig;
import hotel.config.FlywayMigrationRunner;
import hotel.config.SpringConfig;
import hotel.controller.HotelController;
import hotel.exception.HotelException;
import hotel.view.ConsoleView;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/**
 * Точка входа приложения. Сборка объектного графа (composition root) теперь
 * выполняется не вручную, а Spring-контейнером ({@code spring-context}) по
 * Java-based конфигурации {@link SpringConfig}: остальные классы приложения
 * ничего не знают друг о друге напрямую и получают зависимости только через
 * поля, помеченные {@code @Autowired}.
 */
public class Main {

    /** Файл, в который сериализуется состояние программы между запусками. */
    private static final String STATE_PATH = "hotel_state.dat";

    public static void main(String[] args) {
        // Явно задаём UTF-8 для вывода, чтобы кириллица корректно отображалась
        // независимо от локали операционной системы.
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        // Файл конфигурации должен существовать ДО старта Spring-контекста,
        // поскольку бин propertySourcesPlaceholderConfigurer (см. SpringConfig)
        // читает его уже на этапе инициализации контекста.
        AppConfig.ensureConfigFileExists();

        // Версионирование БД (Flyway): при каждом запуске приложения проверяем каталог
        // миграций (classpath:db/migration) на наличие ещё не применённых к БД скриптов
        // и автоматически выполняем их - ДО того, как Spring-контекст и JDBC/JPA-слои
        // впервые обратятся к базе данных. См. hotel.config.FlywayMigrationRunner.
        FlywayMigrationRunner.migrate();

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(SpringConfig.class)) {

            HotelController controller = context.getBean(HotelController.class);

            // При старте пытаемся восстановить ранее сохранённое состояние.
            // Если сохранённого состояния ещё нет (первый запуск) - заполняем демо-данными.
            boolean restored = controller.loadState(STATE_PATH);
            if (!restored) {
                seedDemoData(controller);
            }

            // Дополнительная подстраховка на случай аварийного/принудительного завершения
            // (Ctrl+C, System.exit и т.п.) - состояние всё равно будет сохранено.
            Runtime.getRuntime().addShutdownHook(new Thread(() -> saveStateSafely(controller)));

            try {
                ConsoleView view = context.getBean(ConsoleView.class);
                view.run();
            } catch (HotelException e) {
                System.out.println("Критическая ошибка приложения: " + e.getMessage());
            } catch (RuntimeException e) {
                // Последний рубеж защиты: приложение не должно "падать" с трассировкой стека
                // на глазах у пользователя.
                System.out.println("Непредвиденная критическая ошибка: " + e.getMessage());
            } finally {
                // Штатное завершение (в т.ч. после перехваченной ошибки) - сохраняем состояние.
                saveStateSafely(controller);
            }
        }
    }

    private static void saveStateSafely(HotelController controller) {
        try {
            controller.saveState(STATE_PATH);
        } catch (RuntimeException e) {
            System.out.println("Не удалось сохранить состояние приложения: " + e.getMessage());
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
