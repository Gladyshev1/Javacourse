package hotel.factory;

import java.util.List;

/** Абстракция вывода информации пользователю (часть "семейства" объектов UI). */
public interface OutputRenderer {
    void print(String message);
    void printLine();
    void printError(String message);
    void printHeader(String title);
    void printList(List<?> items);
}
