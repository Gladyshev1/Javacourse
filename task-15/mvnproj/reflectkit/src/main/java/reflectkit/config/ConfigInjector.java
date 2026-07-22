package reflectkit.config;

import reflectkit.config.annotation.ConfigProperty;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Модуль автоматического конфигурирования программы через Reflection API.
 *
 * На вход подаётся произвольный объект, поля которого помечены аннотацией
 * {@link ConfigProperty}. Для каждого такого поля модуль:
 *  1) определяет файл конфигурации (атрибут {@code configFileName});
 *  2) определяет имя свойства в этом файле (атрибут {@code propertyName});
 *  3) читает строковое значение свойства и преобразует его к типу поля
 *     (с учётом атрибутов {@code type}/{@code elementType} для элементарных
 *     значений, массивов и коллекций);
 *  4) записывает результат в поле, даже если оно {@code private} (для этого
 *     используется {@link Field#setAccessible(boolean)}).
 *
 * Модуль полностью независим от остальной системы: он ничего не знает
 * о классах конкретного приложения, работает только через Reflection API
 * и стандартный {@link Properties}.
 */
public final class ConfigInjector {

    /** Кэш уже прочитанных property-файлов, чтобы не перечитывать один и тот же файл повторно. */
    private static final Map<String, Properties> FILE_CACHE = new ConcurrentHashMap<>();

    private ConfigInjector() {
    }

    /**
     * Конфигурирует все аннотированные {@link ConfigProperty} поля переданного объекта
     * (включая поля, унаследованные от родительских классов), беря значения
     * из файлов, указанных в самих аннотациях (или из файла по умолчанию).
     */
    public static void configure(Object target) {
        if (target == null) {
            throw new ConfigInjectionException("Нельзя сконфигурировать null-объект.");
        }
        for (Class<?> clazz = target.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            for (Field field : clazz.getDeclaredFields()) {
                ConfigProperty annotation = field.getAnnotation(ConfigProperty.class);
                if (annotation == null) {
                    continue;
                }
                configureField(target, clazz, field, annotation);
            }
        }
    }

    /** Сбрасывает кэш прочитанных файлов (полезно, если файл конфигурации мог измениться на диске). */
    public static void clearCache() {
        FILE_CACHE.clear();
    }

    // ============================= Обработка одного поля =============================

    private static void configureField(Object target, Class<?> declaringClass, Field field, ConfigProperty annotation) {
        String fileName = annotation.configFileName();
        Properties props = loadProperties(fileName);

        String propertyName = resolvePropertyName(annotation, declaringClass, field);
        String rawValue = props.getProperty(propertyName);
        if (rawValue == null) {
            // Свойство не найдено - поле остаётся со своим текущим (например, дефолтным) значением.
            return;
        }

        Object value = convertToFieldType(rawValue.trim(), field, annotation);
        writeField(target, field, value);
    }

    private static String resolvePropertyName(ConfigProperty annotation, Class<?> declaringClass, Field field) {
        if (!annotation.propertyName().isEmpty()) {
            return annotation.propertyName();
        }
        return declaringClass.getSimpleName() + "." + field.getName();
    }

    private static void writeField(Object target, Field field, Object value) {
        try {
            field.setAccessible(true);
            field.set(target, value);
        } catch (IllegalAccessException e) {
            throw new ConfigInjectionException("Нет доступа к полю '" + field.getName()
                    + "' класса " + field.getDeclaringClass().getName() + ".", e);
        } catch (IllegalArgumentException e) {
            throw new ConfigInjectionException("Значение '" + value + "' несовместимо с типом поля '"
                    + field.getName() + "' (" + field.getType().getSimpleName() + ").", e);
        }
    }

    // ============================= Загрузка property-файла =============================

    private static Properties loadProperties(String fileName) {
        return FILE_CACHE.computeIfAbsent(fileName, ConfigInjector::readPropertiesFile);
    }

    private static Properties readPropertiesFile(String fileName) {
        Properties props = new Properties();
        Path path = Path.of(fileName);
        if (!Files.exists(path)) {
            // Отсутствие файла - не ошибка модуля: вызывающая сторона сама решает,
            // создавать ли файл конфигурации по умолчанию. Поля просто останутся
            // с текущими (дефолтными) значениями.
            return props;
        }
        try (InputStream in = Files.newInputStream(path)) {
            props.load(in);
        } catch (IOException e) {
            throw new ConfigInjectionException("Не удалось прочитать файл конфигурации '" + fileName + "'.", e);
        }
        return props;
    }

    // ============================= Преобразование значения =============================

    private static Object convertToFieldType(String rawValue, Field field, ConfigProperty annotation) {
        Class<?> fieldType = field.getType();

        if (fieldType.isArray()) {
            Class<?> componentType = resolveElementType(annotation, fieldType.getComponentType());
            List<String> tokens = splitList(rawValue);
            Object array = Array.newInstance(componentType, tokens.size());
            for (int i = 0; i < tokens.size(); i++) {
                Array.set(array, i, convertScalar(tokens.get(i), componentType));
            }
            return array;
        }

        if (Collection.class.isAssignableFrom(fieldType)) {
            Class<?> elementType = resolveElementType(annotation, null);
            List<String> tokens = splitList(rawValue);
            Collection<Object> collection = createCollectionInstance(fieldType);
            for (String token : tokens) {
                collection.add(convertScalar(token, elementType));
            }
            return collection;
        }

        Class<?> conversionType = resolveScalarType(annotation, fieldType);
        return convertScalar(rawValue, conversionType);
    }

    /** Для массивов приоритет отдаётся реальному типу компонента массива (он известен через Reflection). */
    private static Class<?> resolveElementType(ConfigProperty annotation, Class<?> fromArrayComponent) {
        if (fromArrayComponent != null) {
            return fromArrayComponent;
        }
        return annotation.elementType();
    }

    /**
     * Определяет тип, к которому нужно привести элементарное (нессылочное/не-коллекционное) значение:
     * явно заданный в аннотации {@code type}, иначе - фактический тип поля,
     * иначе (если тип поля "общий", например {@link Object}) - {@link String}.
     */
    private static Class<?> resolveScalarType(ConfigProperty annotation, Class<?> fieldType) {
        if (annotation.type() != Void.class) {
            return annotation.type();
        }
        if (fieldType == Object.class) {
            return String.class;
        }
        return fieldType;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Collection<Object> createCollectionInstance(Class<?> fieldType) {
        if (fieldType.isInterface()) {
            if (Set.class.isAssignableFrom(fieldType)) {
                return new LinkedHashSet<>();
            }
            return new ArrayList<>();
        }
        try {
            return (Collection<Object>) fieldType.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new ConfigInjectionException("Не удалось создать экземпляр коллекции типа "
                    + fieldType.getName() + " (нет доступного конструктора без параметров).", e);
        }
    }

    private static List<String> splitList(String rawValue) {
        List<String> result = new ArrayList<>();
        if (rawValue.isBlank()) {
            return result;
        }
        for (String token : rawValue.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object convertScalar(String raw, Class<?> type) {
        try {
            if (type == String.class) {
                return raw;
            }
            if (type == Boolean.class || type == boolean.class) {
                return parseBoolean(raw);
            }
            if (type == Integer.class || type == int.class) {
                return Integer.parseInt(raw);
            }
            if (type == Long.class || type == long.class) {
                return Long.parseLong(raw);
            }
            if (type == Double.class || type == double.class) {
                return Double.parseDouble(raw.replace(',', '.'));
            }
            if (type == Float.class || type == float.class) {
                return Float.parseFloat(raw.replace(',', '.'));
            }
            if (type == Short.class || type == short.class) {
                return Short.parseShort(raw);
            }
            if (type == Byte.class || type == byte.class) {
                return Byte.parseByte(raw);
            }
            if (type == Character.class || type == char.class) {
                if (raw.length() != 1) {
                    throw new ConfigInjectionException("Значение '" + raw + "' должно состоять ровно из одного символа.");
                }
                return raw.charAt(0);
            }
            if (type.isEnum()) {
                return Enum.valueOf((Class<Enum>) type, raw.toUpperCase());
            }
            // Попытка использовать конструктор от одного аргумента String (для собственных value-типов).
            return type.getConstructor(String.class).newInstance(raw);
        } catch (ConfigInjectionException e) {
            throw e;
        } catch (NumberFormatException e) {
            throw new ConfigInjectionException("Значение '" + raw + "' нельзя преобразовать к типу "
                    + type.getSimpleName() + ".", e);
        } catch (IllegalArgumentException e) {
            throw new ConfigInjectionException("Значение '" + raw + "' недопустимо для типа "
                    + type.getSimpleName() + (type.isEnum() ? " (допустимые значения: " + java.util.Arrays.toString(type.getEnumConstants()) + ")" : "") + ".", e);
        } catch (ReflectiveOperationException e) {
            throw new ConfigInjectionException("Тип " + type.getName()
                    + " не поддерживается модулем конфигурирования: нет конструктора от одного параметра String.", e);
        }
    }

    private static boolean parseBoolean(String raw) {
        if (raw.equalsIgnoreCase("true")) {
            return true;
        }
        if (raw.equalsIgnoreCase("false")) {
            return false;
        }
        throw new ConfigInjectionException("Значение '" + raw + "' должно быть true либо false.");
    }
}
