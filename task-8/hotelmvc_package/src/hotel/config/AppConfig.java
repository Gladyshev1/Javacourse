package hotel.config;

import hotel.model.RoomStatus;
import reflectkit.config.ConfigInjector;
import reflectkit.config.annotation.ConfigProperty;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Конфигурация приложения. Заполнение полей значениями из property-файла
 * выполняется не вручную, а модулем автоматического конфигурирования
 * {@link ConfigInjector} по аннотациям {@link ConfigProperty} - см. пакет
 * {@code reflectkit.config}, который не зависит от классов этого приложения.
 *
 * Если файл конфигурации отсутствует при первом запуске, он создаётся
 * автоматически со значениями по умолчанию (и пояснениями к каждому ключу),
 * чтобы пользователь мог отредактировать его перед следующим запуском.
 *
 * Singleton: конфигурация в приложении одна, доступ - через {@link #getInstance()}.
 */
public final class AppConfig {

    public static final String DEFAULT_PATH = ConfigProperty.DEFAULT_CONFIG_FILE;

    private static final AppConfig INSTANCE = new AppConfig();

    /** Разрешено ли вручную изменять статус номера (пункт меню "Изменить статус номера"). */
    @ConfigProperty(propertyName = "room.statusChangeAllowed")
    private boolean roomStatusChangeAllowed = true;

    /** Сколько последних записей о постояльцах номера показывать в истории. */
    @ConfigProperty(propertyName = "room.historyLimit")
    private int roomHistoryLimit = 3;

    /**
     * Статус, который присваивается вновь добавленному номеру.
     * Демонстрирует конфигурирование поля типа enum через {@link ConfigProperty}.
     */
    @ConfigProperty(propertyName = "room.defaultStatus")
    private RoomStatus defaultRoomStatus = RoomStatus.FREE;

    /**
     * Адреса администраторов, которым можно направлять уведомления.
     * Демонстрирует конфигурирование поля-коллекции (список через запятую в файле)
     * через {@link ConfigProperty}.
     */
    @ConfigProperty(propertyName = "app.adminEmails", elementType = String.class)
    private List<String> adminEmails = List.of();

    private String loadedFrom = "(значения по умолчанию, файл не загружался)";

    private AppConfig() {
    }

    public static AppConfig getInstance() {
        return INSTANCE;
    }

    /** Загружает конфигурацию из файла по умолчанию ({@value #DEFAULT_PATH}). */
    public void load() {
        load(DEFAULT_PATH);
    }

    /**
     * Загружает конфигурацию из указанного property-файла.
     * Если файл не существует - создаёт его со значениями по умолчанию.
     * Собственно заполнение полей значениями из файла делегируется модулю
     * {@link ConfigInjector}: он находит все поля, помеченные {@link ConfigProperty},
     * и через Reflection API записывает в них разобранные значения из файла.
     * Некорректные или отсутствующие отдельные значения не прерывают загрузку -
     * такие поля остаются со своими значениями по умолчанию.
     */
    public void load(String path) {
        File file = new File(path);
        if (!file.exists()) {
            writeDefaultFile(file);
        }

        try {
            ConfigInjector.configure(this);
            loadedFrom = file.getAbsolutePath();
        } catch (RuntimeException e) {
            System.out.println("Предупреждение: не удалось полностью прочитать файл конфигурации '" + path
                    + "' (" + e.getMessage() + "). Часть значений использует настройки по умолчанию.");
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
        return adminEmails;
    }

    /** Формирует человекочитаемое описание текущей конфигурации через Reflection API. */
    public String describe() {
        StringBuilder sb = new StringBuilder("Источник конфигурации: ").append(loadedFrom);
        for (Field field : AppConfig.class.getDeclaredFields()) {
            if (!field.isAnnotationPresent(ConfigProperty.class)) {
                continue;
            }
            field.setAccessible(true);
            try {
                sb.append(System.lineSeparator())
                        .append("  ").append(field.getName()).append(" = ").append(field.get(this));
            } catch (IllegalAccessException ignored) {
                // поля модуля конфигурирования всегда доступны через setAccessible(true) выше
            }
        }
        return sb.toString();
    }

    // ============================= Создание файла по умолчанию =============================

    private void writeDefaultFile(File file) {
        String content =
                "# Файл конфигурации приложения \"Электронный администратор гостиницы\".\n" +
                "# Формат: java.util.Properties (ключ=значение, строки с # - комментарии).\n" +
                "# Заполнение полей AppConfig из этого файла выполняется автоматически модулем\n" +
                "# reflectkit.config по аннотациям @ConfigProperty (см. hotel.config.AppConfig).\n" +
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
