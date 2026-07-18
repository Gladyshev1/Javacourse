package reflectkit.di.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Помечает поле, в которое DI-контейнер должен внедрить зависимость.
 *
 * По умолчанию контейнер ищет (либо создаёт) зависимость по объявленному
 * типу поля - это удобно для конкретных классов, но для полей-интерфейсов
 * (например, {@code InputProvider}) контейнеру нужно заранее знать
 * привязку "интерфейс -> реализация" (регистрируется через
 * {@code DIContainer.bind(...)} или {@code DIContainer.registerInstance(...)}
 * в точке сборки приложения).
 *
 * Атрибут {@link #value()} позволяет явно указать конкретную реализацию
 * прямо в аннотации, не создавая привязку в контейнере.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Inject {

    /**
     * Явно заданный тип реализации, который нужно внедрить в поле.
     * По умолчанию ({@code Void.class}) используется тип, объявленный у поля,
     * либо привязка, зарегистрированная в контейнере для этого типа.
     */
    Class<?> value() default Void.class;
}
