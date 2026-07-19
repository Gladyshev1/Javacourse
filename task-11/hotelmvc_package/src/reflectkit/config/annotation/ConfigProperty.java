package reflectkit.config.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Аннотация автоматического конфигурирования поля значением из property-файла.
 *
 * Модуль {@code reflectkit.config} - полностью самостоятельный: он не зависит
 * ни от одного класса конкретного приложения (пакет {@code hotel.*}) и может
 * быть переиспользован в любом другом проекте без изменений.
 *
 * Аннотацией можно пометить поле любого вида:
 *  - элементарное значение (примитив/обёртка, String, enum);
 *  - ссылку на объект, для которого существует конструктор от одного
 *    аргумента String (например, собственный value-объект);
 *  - массив;
 *  - коллекцию ({@link java.util.List} или {@link java.util.Set}).
 *
 * Все атрибуты аннотации опциональны.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ConfigProperty {

    /**
     * Имя файла конфигурации, из которого нужно брать значение.
     * По умолчанию - имя файла конфигурации по умолчанию для всего модуля
     * ({@value #DEFAULT_CONFIG_FILE}).
     */
    String configFileName() default DEFAULT_CONFIG_FILE;

    /** Имя файла конфигурации по умолчанию (используется, если {@link #configFileName()} не указан явно). */
    String DEFAULT_CONFIG_FILE = "config.properties";

    /**
     * Имя свойства (ключа) в property-файле.
     * По умолчанию - "ИМЯ_КЛАССА.ИМЯ_ПОЛЯ" (например, {@code AppConfig.roomHistoryLimit}).
     */
    String propertyName() default "";

    /**
     * Целевой тип, в который нужно преобразовать строковое значение свойства.
     * По умолчанию (значение {@code Void.class}) используется фактический тип поля;
     * если тип поля определить/преобразовать однозначно нельзя (например, поле
     * объявлено как обобщённый {@code Object}), значение остаётся типа {@link String}.
     */
    Class<?> type() default Void.class;

    /**
     * Тип элементов - используется только для полей-массивов и полей-коллекций,
     * значение которых в файле задаётся списком через запятую.
     * По умолчанию элементы конфигурируются как {@link String}.
     */
    Class<?> elementType() default String.class;
}
