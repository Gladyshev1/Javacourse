package hotel.db;

import hotel.exception.DaoException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Единая точка получения JDBC-соединения с базой данных.
 * <p>
 * И сам класс, и хранимое им соединение существуют в приложении в
 * единственном экземпляре (Singleton): доступ - только через
 * {@link #getInstance()}, а метод {@link #getConnection()} всегда
 * возвращает один и тот же объект {@link Connection}, лениво создавая
 * его при первом обращении и прозрачно пересоздавая, только если
 * предыдущее соединение оказалось закрыто/невалидно.
 * <p>
 * Настройки подключения (драйвер, URL, логин, пароль) читаются из
 * property-файла - см. {@link DbConstants#DB_PROPERTIES_FILE}.
 */
public final class ConnectionManager {

    private static final ConnectionManager INSTANCE = new ConnectionManager();

    private final Properties properties = new Properties();
    private Connection connection;

    private ConnectionManager() {
        loadProperties(DbConstants.DB_PROPERTIES_FILE);
        registerDriver();
    }

    public static ConnectionManager getInstance() {
        return INSTANCE;
    }

    /**
     * Возвращает единственное активное соединение с БД, создавая его при
     * первом обращении (или пересоздавая, если предыдущее было закрыто).
     */
    public synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(
                        properties.getProperty(DbConstants.KEY_URL),
                        properties.getProperty(DbConstants.KEY_USER),
                        properties.getProperty(DbConstants.KEY_PASSWORD));
            }
            return connection;
        } catch (SQLException e) {
            throw new DaoException("Не удалось установить соединение с базой данных: " + e.getMessage(), e);
        }
    }

    /** Закрывает текущее соединение (например, при завершении работы приложения). */
    public synchronized void closeConnection() {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException e) {
            throw new DaoException("Не удалось закрыть соединение с базой данных: " + e.getMessage(), e);
        } finally {
            connection = null;
        }
    }

    private void loadProperties(String path) {
        Path file = Path.of(path);
        if (!Files.exists(file)) {
            throw new DaoException("Не найден файл конфигурации JDBC-подключения: '" + path
                    + "'. Создайте его на основе db.properties из корня проекта.");
        }
        try (InputStream in = Files.newInputStream(file)) {
            properties.load(in);
        } catch (IOException e) {
            throw new DaoException("Не удалось прочитать файл конфигурации JDBC-подключения '" + path + "'.", e);
        }
    }

    private void registerDriver() {
        String driverClassName = properties.getProperty(DbConstants.KEY_DRIVER);
        try {
            Class.forName(driverClassName);
        } catch (ClassNotFoundException e) {
            throw new DaoException("Не найден класс JDBC-драйвера '" + driverClassName
                    + "'. Убедитесь, что jar-файл драйвера добавлен в classpath (см. каталог lib).", e);
        }
    }
}
