package reflectkit.config;

/**
 * Ошибка автоматического конфигурирования: не удалось прочитать файл,
 * преобразовать значение к требуемому типу или записать его в поле.
 * Unchecked - т.к. в большинстве случаев причина ошибки конфигурации не может
 * быть исправлена самим вызывающим кодом "на лету".
 */
public class ConfigInjectionException extends RuntimeException {

    public ConfigInjectionException(String message) {
        super(message);
    }

    public ConfigInjectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
