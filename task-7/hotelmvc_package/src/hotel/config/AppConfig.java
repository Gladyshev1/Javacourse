package hotel.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Конфигурация приложения, загружаемая из property-файла при помощи
 * {@link java.util.Properties}.
 *
 * Если файл конфигурации отсутствует при первом запуске, он создаётся
 * автоматически со значениями по умолчанию (и пояснениями к каждому ключу),
 * чтобы пользователь мог отредактировать его перед следующим запуском.
 *
 * Singleton: конфигурация в приложении одна, доступ - через {@link #getInstance()}.
 */
public final class AppConfig {

    public static final String DEFAULT_PATH = "config.properties";

    private static final String KEY_ROOM_STATUS_CHANGE_ALLOWED = "room.statusChangeAllowed";
    private static final String KEY_ROOM_HISTORY_LIMIT = "room.historyLimit";

    private static final boolean DEFAULT_ROOM_STATUS_CHANGE_ALLOWED = true;
    private static final int DEFAULT_ROOM_HISTORY_LIMIT = 3;

    private static final AppConfig INSTANCE = new AppConfig();

    private boolean roomStatusChangeAllowed = DEFAULT_ROOM_STATUS_CHANGE_ALLOWED;
    private int roomHistoryLimit = DEFAULT_ROOM_HISTORY_LIMIT;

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
     * Некорректные или отсутствующие отдельные значения не прерывают загрузку:
     * для них молча (с предупреждением в консоль) используются значения по умолчанию.
     */
    public void load(String path) {
        File file = new File(path);
        if (!file.exists()) {
            writeDefaultFile(file);
        }

        Properties props = new Properties();
        try (InputStream in = new FileInputStream(file)) {
            props.load(in);
        } catch (IOException e) {
            System.out.println("Предупреждение: не удалось прочитать файл конфигурации '" + path
                    + "' (" + e.getMessage() + "). Используются значения по умолчанию.");
            return;
        }

        roomStatusChangeAllowed = parseBoolean(props.getProperty(KEY_ROOM_STATUS_CHANGE_ALLOWED),
                KEY_ROOM_STATUS_CHANGE_ALLOWED, DEFAULT_ROOM_STATUS_CHANGE_ALLOWED);
        roomHistoryLimit = parseInt(props.getProperty(KEY_ROOM_HISTORY_LIMIT),
                KEY_ROOM_HISTORY_LIMIT, DEFAULT_ROOM_HISTORY_LIMIT);
        loadedFrom = file.getAbsolutePath();
    }

    // ============================= Значения конфигурации =============================

    /** Разрешено ли вручную изменять статус номера (пункт меню "Изменить статус номера"). */
    public boolean isRoomStatusChangeAllowed() {
        return roomStatusChangeAllowed;
    }

    /** Сколько последних записей о постояльцах номера показывать в истории. */
    public int getRoomHistoryLimit() {
        return roomHistoryLimit;
    }

    public String describe() {
        return "Источник конфигурации: " + loadedFrom + System.lineSeparator()
                + "  " + KEY_ROOM_STATUS_CHANGE_ALLOWED + " = " + roomStatusChangeAllowed
                + " (разрешено ли изменять статус номера)" + System.lineSeparator()
                + "  " + KEY_ROOM_HISTORY_LIMIT + " = " + roomHistoryLimit
                + " (сколько записей истории постояльцев номера показывать)";
    }

    // ============================= Вспомогательные методы =============================

    private boolean parseBoolean(String raw, String key, boolean defaultValue) {
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        String trimmed = raw.trim();
        if (trimmed.equalsIgnoreCase("true")) {
            return true;
        }
        if (trimmed.equalsIgnoreCase("false")) {
            return false;
        }
        System.out.println("Предупреждение: некорректное значение '" + raw + "' для ключа '" + key
                + "' в конфигурации (ожидалось true/false). Используется значение по умолчанию: " + defaultValue);
        return defaultValue;
    }

    private int parseInt(String raw, String key, int defaultValue) {
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        try {
            int value = Integer.parseInt(raw.trim());
            if (value < 0) {
                System.out.println("Предупреждение: значение ключа '" + key + "' не может быть отрицательным ("
                        + raw + "). Используется значение по умолчанию: " + defaultValue);
                return defaultValue;
            }
            return value;
        } catch (NumberFormatException e) {
            System.out.println("Предупреждение: некорректное числовое значение '" + raw + "' для ключа '" + key
                    + "' в конфигурации. Используется значение по умолчанию: " + defaultValue);
            return defaultValue;
        }
    }

    private void writeDefaultFile(File file) {
        String content =
                "# Файл конфигурации приложения \"Электронный администратор гостиницы\".\n" +
                "# Формат: java.util.Properties (ключ=значение, строки с # - комментарии).\n" +
                "# Файл создан автоматически со значениями по умолчанию, его можно редактировать.\n" +
                "\n" +
                "# Разрешено ли вручную изменять статус номера через меню \"Действия -> Изменить статус номера\".\n" +
                "# Допустимые значения: true / false.\n" +
                KEY_ROOM_STATUS_CHANGE_ALLOWED + "=" + DEFAULT_ROOM_STATUS_CHANGE_ALLOWED + "\n" +
                "\n" +
                "# Количество последних записей о постояльцах в истории номера\n" +
                "# (пункт меню \"Просмотр -> Последние 3 постояльца номера\").\n" +
                "# Допустимые значения: неотрицательное целое число.\n" +
                KEY_ROOM_HISTORY_LIMIT + "=" + DEFAULT_ROOM_HISTORY_LIMIT + "\n";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(content);
        } catch (IOException e) {
            System.out.println("Предупреждение: не удалось создать файл конфигурации по умолчанию '"
                    + file.getPath() + "': " + e.getMessage() + ". Используются значения по умолчанию.");
        }
    }
}
