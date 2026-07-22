package hotel.config;

import hotel.db.DbConstants;
import hotel.exception.DaoException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Версионирование схемы базы данных при помощи Flyway.
 * <p>
 * Настройки подключения к БД программно задаются здесь же на основе того же
 * property-файла ({@value DbConstants#DB_PROPERTIES_FILE}), который использует
 * JDBC-слой приложения (см. {@link hotel.db.ConnectionManager}) - таким образом
 * Flyway, JDBC-слой и JPA-слой всегда работают с одной и той же базой данных.
 * <p>
 * SQL-скрипты миграций лежат в {@code src/main/resources/db/migration} (на
 * classpath - {@value #MIGRATIONS_LOCATION}) и именуются по единому правилу
 * Flyway: {@code V<номер>__<описание_на_английском>.sql}, комментарии внутри
 * скриптов - на русском языке, как и весь остальной проект.
 * <p>
 * Метод {@link #migrate()} вызывается из {@link hotel.Main#main(String[])}
 * один раз при старте приложения, ДО создания Spring-контекста и до первого
 * обращения к БД через JDBC/JPA - Flyway сравнивает список миграций на
 * classpath с таблицей {@code flyway_schema_history} в самой базе данных и
 * автоматически выполняет только те миграции, которые ещё не применялись.
 */
public final class FlywayMigrationRunner {

    private static final Logger LOGGER = LogManager.getLogger(FlywayMigrationRunner.class);

    /** Каталог с SQL-скриптами миграций на classpath. */
    private static final String MIGRATIONS_LOCATION = "classpath:db/migration";

    private FlywayMigrationRunner() {
    }

    /** Применяет невыполненные миграции, используя настройки подключения по умолчанию. */
    public static void migrate() {
        migrate(DbConstants.DB_PROPERTIES_FILE);
    }

    /** Применяет невыполненные миграции, используя настройки подключения из указанного файла. */
    public static void migrate(String dbPropertiesPath) {
        Properties properties = loadProperties(dbPropertiesPath);

        Flyway flyway = Flyway.configure()
                .dataSource(
                        properties.getProperty(DbConstants.KEY_URL),
                        properties.getProperty(DbConstants.KEY_USER),
                        properties.getProperty(DbConstants.KEY_PASSWORD))
                .locations(MIGRATIONS_LOCATION)
                // Если Flyway подключается к уже существующей вручную созданной БД
                // (например, оставшейся от старого db/ddl.sql) - считаем её версией "0"
                // и накатываем поверх только новые миграции вместо падения с ошибкой.
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .load();

        LOGGER.info("Запуск миграций Flyway (каталог '{}')...", MIGRATIONS_LOCATION);
        try {
            MigrateResult result = flyway.migrate();
            if (result.migrationsExecuted == 0) {
                LOGGER.info("Невыполненных миграций не найдено, схема БД актуальна (версия: {}).",
                        result.targetSchemaVersion);
            } else {
                LOGGER.info("Выполнено миграций: {}. Текущая версия схемы БД: {}.",
                        result.migrationsExecuted, result.targetSchemaVersion);
            }
        } catch (RuntimeException e) {
            LOGGER.error("Не удалось выполнить миграции Flyway: {}", e.getMessage(), e);
            throw new DaoException("Не удалось выполнить миграции базы данных: " + e.getMessage(), e);
        }
    }

    private static Properties loadProperties(String path) {
        Properties properties = new Properties();
        Path file = resolvePropertiesFile(path);
        if (file == null) {
            throw new DaoException("Не найден файл конфигурации JDBC-подключения: '" + path
                    + "'. Создайте его на основе db.properties из корня модуля hotel-app. Также убедитесь, "
                    + "что рабочая директория (Working directory) конфигурации запуска в IDE указывает "
                    + "на папку модуля hotel-app (см. Run/Debug Configurations), а не на корень проекта.");
        }
        try (InputStream in = Files.newInputStream(file)) {
            properties.load(in);
        } catch (IOException e) {
            throw new DaoException("Не удалось прочитать файл конфигурации JDBC-подключения '"
                    + file + "'.", e);
        }
        return properties;
    }

    /**
     * Ищет property-файл сначала по пути "как есть" (относительно текущей рабочей
     * директории процесса), а затем - на случай, если IDE запустила приложение с
     * рабочей директорией, равной корню многомодульного проекта, а не папке модуля
     * hotel-app, - по пути "hotel-app/&lt;path&gt;". Возвращает {@code null}, если файл
     * не найден ни там, ни там.
     */
    private static Path resolvePropertiesFile(String path) {
        Path direct = Path.of(path);
        if (Files.exists(direct)) {
            return direct;
        }
        Path underHotelApp = Path.of("hotel-app", path);
        if (Files.exists(underHotelApp)) {
            return underHotelApp;
        }
        return null;
    }
}
