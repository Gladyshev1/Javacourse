package reflectkit.di;

import reflectkit.di.annotation.Component;
import reflectkit.di.annotation.Inject;
import reflectkit.di.annotation.Scope;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Простой DI-контейнер, реализующий внедрение зависимостей (Dependency Injection)
 * через Reflection API.
 *
 * Контейнер работает с "точкой сборки" (composition root - как правило, {@code Main}),
 * где регистрируются:
 *  - готовые экземпляры, которые контейнер не должен создавать сам
 *    ({@link #registerInstance(Class, Object)}) - например, объекты, требующие
 *    сложной инициализации или созданные другой фабрикой;
 *  - привязки "абстракция -> реализация" ({@link #bind(Class, Class)}) - для полей,
 *    объявленных как интерфейс;
 *  - обычные классы-компоненты ({@link #register(Class)}).
 *
 * После регистрации все зависимости внедряются автоматически: контейнер
 * рекурсивно создаёт объекты и заполняет поля, помеченные {@link Inject},
 * не требуя от классов-компонентов ничего, кроме конструктора без параметров.
 *
 * Модуль полностью самостоятелен и не зависит от классов конкретного приложения.
 */
public class DIContainer {

    private final Map<Class<?>, Class<?>> bindings = new HashMap<>();
    private final Map<Class<?>, Object> singletons = new HashMap<>();
    private final Set<Class<?>> resolutionInProgress = new HashSet<>();

    /**
     * Регистрирует готовый экземпляр как реализацию указанного типа (интерфейса
     * или класса). Экземпляр в дальнейшем используется как singleton
     * и сам контейнером не создаётся и не инициализируется полями.
     */
    public DIContainer registerInstance(Class<?> type, Object instance) {
        singletons.put(type, instance);
        bindings.put(type, instance.getClass());
        return this;
    }

    /** Регистрирует привязку "абстракция -> конкретная реализация". */
    public DIContainer bind(Class<?> abstraction, Class<?> implementation) {
        bindings.put(abstraction, implementation);
        return this;
    }

    /** Регистрирует конкретный класс-компонент (сам себе и абстракция, и реализация). */
    public DIContainer register(Class<?> componentType) {
        return bind(componentType, componentType);
    }

    /**
     * Возвращает экземпляр указанного типа, при необходимости создавая его
     * и рекурсивно внедряя все его зависимости.
     */
    public <T> T getInstance(Class<T> type) {
        if (singletons.containsKey(type)) {
            return type.cast(singletons.get(type));
        }

        Class<?> implementationClass = bindings.getOrDefault(type, type);

        if (resolutionInProgress.contains(implementationClass)) {
            throw new DependencyInjectionException("Обнаружена циклическая зависимость при создании компонента "
                    + implementationClass.getName() + ".");
        }

        resolutionInProgress.add(implementationClass);
        try {
            Object instance = instantiate(implementationClass);
            injectFields(instance);

            if (resolveScope(implementationClass) == Scope.SINGLETON) {
                singletons.put(type, instance);
                singletons.put(implementationClass, instance);
            }
            return type.cast(instance);
        } finally {
            resolutionInProgress.remove(implementationClass);
        }
    }

    // ============================= Создание экземпляра =============================

    private Object instantiate(Class<?> implementationClass) {
        try {
            Constructor<?> constructor = implementationClass.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (NoSuchMethodException e) {
            throw new DependencyInjectionException("Компонент " + implementationClass.getName()
                    + " не может быть создан DI-контейнером: нет конструктора без параметров. "
                    + "Компоненты, управляемые контейнером, должны получать зависимости "
                    + "через поля с аннотацией @Inject, а не через конструктор.", e);
        } catch (ReflectiveOperationException e) {
            throw new DependencyInjectionException("Не удалось создать экземпляр компонента "
                    + implementationClass.getName() + ".", e);
        }
    }

    // ============================= Внедрение зависимостей =============================

    private void injectFields(Object instance) {
        for (Class<?> clazz = instance.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            for (Field field : clazz.getDeclaredFields()) {
                Inject annotation = field.getAnnotation(Inject.class);
                if (annotation == null) {
                    continue;
                }
                Class<?> dependencyType = annotation.value() != Void.class ? annotation.value() : field.getType();
                Object dependency = getInstance(dependencyType);
                setField(instance, field, dependency);
            }
        }
    }

    private void setField(Object instance, Field field, Object value) {
        try {
            field.setAccessible(true);
            field.set(instance, value);
        } catch (IllegalAccessException e) {
            throw new DependencyInjectionException("Нет доступа к полю '" + field.getName()
                    + "' класса " + field.getDeclaringClass().getName() + " для внедрения зависимости.", e);
        }
    }

    private Scope resolveScope(Class<?> implementationClass) {
        Component annotation = implementationClass.getAnnotation(Component.class);
        return annotation != null ? annotation.scope() : Scope.SINGLETON;
    }
}
