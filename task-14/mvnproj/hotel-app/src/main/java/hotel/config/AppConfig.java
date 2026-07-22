package hotel.config;

import hotel.model.RoomStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Конфигурация приложения. Заполнение полей значениями из property-файла
 * ({@value #DEFAULT_PATH}) выполняется не вручную, а самим Spring-контейнером
 * через аннотацию {@link Value} - см. бин {@code propertySourcesPlaceholderConfigurer}
 * в {@link SpringConfig}, который читает файл и подставляет значения его ключей
 * в места, помеченные {@code ${...}}.
 *
 * Класс сам является Spring-бином (аннотация {@link Component}), поэтому
 * Spring-контейнер гарантирует единственный экземпляр (singleton scope
 * по умолчанию) и внедряет его во все зависимые компоненты (например,
 * {@link hotel.model.Hotel} и {@link hotel.controller.HotelController})
 * через {@code @Autowired}.
 */
@Component
public class AppConfig {

    /** Файл конфигурации (java.util.Properties). Создаётся автоматически при первом запуске. */
    public static final String DEFAULT_PATH = "config.properties";

    /** Разрешено ли вручную изменять статус номера (пункт меню "Изменить статус номера"). */
    @Value("${room.statusChangeAllowed:true}")
    private boolean roomStatusChangeAllowed;

    /** Сколько последних записей о постояльцах номера показывать в истории. */
    @Value("${room.historyLimit:3}")
    private int roomHistoryLimit;

    /**
     * Статус, который присваивается вновь добавленному номеру.
     * Демонстрирует внедрение значения типа enum через {@link Value}
     * (Spring сам преобразует строку из property-файла в константу перечисления).
     */
    @Value("${room.defaultStatus:FREE}")
    private RoomStatus defaultRoomStatus;

    /**
     * Адреса администраторов, которым можно направлять уведомления - список через запятую
     * в файле конфигурации (ключ {@code app.adminEmails}). Значение приходит из Spring
     * одной строкой ({@code adminEmailsRaw}), а в удобный {@code List<String>}
     * преобразуется в {@link #getAdminEmails()}.
     */
    @Value("${app.adminEmails:}")
    private String adminEmailsRaw;

    private AppConfig() {
    }

    /**
     * Гарантирует, что файл конфигурации по умолчанию существует на диске -
     * при необходимости создаёт его со значениями по умолчанию и пояснениями
     * к каждому ключу. Вызывается из {@code Main} ДО создания Spring-контекста,
     * поскольку бин {@code propertySourcesPlaceholderConfigurer} должен прочитать
     * файл уже на этапе старта контекста.
     */
    public static void ensureConfigFileExists() {
        ensureConfigFileExists(DEFAULT_PATH);
    }

    /** То же самое, но для произвольного пути к файлу конфигурации. */
    public static void ensureConfigFileExists(String path) {
        File file = new File(path);
        if (!file.exists()) {
            writeDefaultFile(file);
        }
    }

    // ============================= Значения конфигурации =============================

    public boolean isRoomStatusChangeAllowed() {
        return roomStatusChangeAllowed;
    }

    public int getRoomHistoryLimit() {
        return roomHistoryLimit;
    }

    public RoomStatus getDefaultRoomStatus() {
        return defaultRoomStatus;
    }

    public List<String> getAdminEmails() {
        if (adminEmailsRaw == null || adminEmailsRaw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(adminEmailsRaw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /** Формирует человекочитаемое описание текущей конфигурации через Reflection API. */
    public String describe() {
        StringBuilder sb = new StringBuilder("Источник конфигурации: Spring PropertySourcesPlaceholderConfigurer (")
                .append(DEFAULT_PATH).append(")");
        for (Field field : AppConfig.class.getDeclaredFields()) {
            if (!field.isAnnotationPresent(Value.class)) {
                continue;
            }
            field.setAccessible(true);
            try {
                sb.append(System.lineSeparator())
                        .append("  ").append(field.getName()).append(" = ").append(field.get(this));
            } catch (IllegalAccessException ignored) {
                // поле доступно благодаря setAccessible(true) выше
            }
        }
        return sb.toString();
    }

    // ============================= Создание файла по умолчанию =============================

    private static void writeDefaultFile(File file) {
        String content =
                "# Файл конфигурации приложения \"Электронный администратор гостиницы\".\n" +
                "# Формат: java.util.Properties (ключ=значение, строки с # - комментарии).\n" +
                "# Заполнение полей AppConfig из этого файла выполняется автоматически Spring-ом\n" +
                "# (бин propertySourcesPlaceholderConfigurer, см. hotel.config.SpringConfig)\n" +
                "# по аннотациям @Value (см. hotel.config.AppConfig).\n" +
                "# Файл создан автоматически со значениями по умолчанию, его можно редактировать.\n" +
                "\n" +
                "# Разрешено ли вручную изменять статус номера через меню \"Действия -> Изменить статус номера\".\n" +
                "# Допустимые значения: true / false.\n" +
                "room.statusChangeAllowed=true\n" +
                "\n" +
                "# Количество последних записей о постояльцах в истории номера\n" +
                "# (пункт меню \"Просмотр -> Последние 3 постояльца номера\").\n" +
                "# Допустимые значения: неотрицательное целое число.\n" +
                "room.historyLimit=3\n" +
                "\n" +
                "# Статус, присваиваемый вновь добавляемому номеру.\n" +
                "# Допустимые значения: FREE / OCCUPIED / MAINTENANCE.\n" +
                "room.defaultStatus=FREE\n" +
                "\n" +
                "# Адреса администраторов для уведомлений, через запятую (можно оставить пустым).\n" +
                "app.adminEmails=\n";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(content);
        } catch (IOException e) {
            System.out.println("Предупреждение: не удалось создать файл конфигурации по умолчанию '"
                    + file.getPath() + "': " + e.getMessage() + ". Используются значения по умолчанию.");
        }
    }
}
