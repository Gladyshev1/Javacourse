package hotel.db;

/**
 * Константы, связанные с настройкой и работой JDBC-подключения.
 * Все "магические" строковые литералы (путь к файлу конфигурации, имена
 * ключей property-файла) вынесены сюда, чтобы не дублироваться по коду.
 */
public final class DbConstants {

    /** Путь к файлу конфигурации JDBC-подключения по умолчанию. */
    public static final String DB_PROPERTIES_FILE = "db.properties";

    /** Ключ property: полное имя класса JDBC-драйвера. */
    public static final String KEY_DRIVER = "db.driver";

    /** Ключ property: JDBC URL подключения к базе данных. */
    public static final String KEY_URL = "db.url";

    /** Ключ property: имя пользователя БД. */
    public static final String KEY_USER = "db.user";

    /** Ключ property: пароль пользователя БД. */
    public static final String KEY_PASSWORD = "db.password";

    private DbConstants() {
    }
}
