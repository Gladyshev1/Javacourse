package reflectkit.di.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Помечает класс как компонент, которым управляет DI-контейнер
 * ({@code reflectkit.di.DIContainer}): контейнер умеет создавать его экземпляры
 * и внедрять в него зависимости (поля, помеченные {@link Inject}).
 *
 * Модуль {@code reflectkit.di} самостоятелен и не зависит от классов
 * конкретного приложения.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Component {

    /** Область видимости создаваемого экземпляра. По умолчанию - один общий экземпляр (singleton). */
    Scope scope() default Scope.SINGLETON;
}
