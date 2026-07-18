package hotel.factory;

import hotel.view.console.ConsoleInputProvider;
import hotel.view.console.ConsoleOutputRenderer;

import java.util.Scanner;

/** Конкретная фабрика: создаёт семейство консольных UI-компонентов. */
public class ConsoleUIComponentFactory implements UIComponentFactory {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public InputProvider createInputProvider() {
        return new ConsoleInputProvider(scanner);
    }

    @Override
    public OutputRenderer createOutputRenderer() {
        return new ConsoleOutputRenderer();
    }
}
