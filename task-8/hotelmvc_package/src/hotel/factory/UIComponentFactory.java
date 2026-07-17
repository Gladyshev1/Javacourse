package hotel.factory;

/**
 * Абстрактная фабрика (Abstract Factory).
 * Создаёт согласованное семейство UI-компонентов (источник ввода + вывод).
 * Сейчас есть только консольная реализация, но контроллер и View работают
 * исключительно через эту фабрику - поэтому позже можно добавить,
 * например, GraphicalUIComponentFactory, не трогая остальной код.
 */
public interface UIComponentFactory {
    InputProvider createInputProvider();
    OutputRenderer createOutputRenderer();
}
