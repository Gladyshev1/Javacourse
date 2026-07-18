package hotel.view.console;

import hotel.factory.OutputRenderer;

import java.util.List;

public class ConsoleOutputRenderer implements OutputRenderer {

    @Override
    public void print(String message) {
        System.out.println(message);
    }

    @Override
    public void printLine() {
        System.out.println();
    }

    @Override
    public void printError(String message) {
        System.out.println("Ошибка: " + message);
    }

    @Override
    public void printHeader(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    @Override
    public void printList(List<?> items) {
        if (items.isEmpty()) {
            System.out.println("(список пуст)");
            return;
        }
        items.forEach(System.out::println);
    }
}
