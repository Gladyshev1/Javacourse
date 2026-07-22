package reflectkit.di;

/**
 * Ошибка сборки объектного графа: не удалось создать компонент, внедрить
 * в него зависимость или обнаружена циклическая зависимость между компонентами.
 */
public class DependencyInjectionException extends RuntimeException {

    public DependencyInjectionException(String message) {
        super(message);
    }

    public DependencyInjectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
