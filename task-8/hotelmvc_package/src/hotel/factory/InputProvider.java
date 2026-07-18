package hotel.factory;

import java.time.LocalDate;

/** Абстракция источника пользовательского ввода (часть "семейства" объектов UI). */
public interface InputProvider {
    String readLine(String prompt);
    int readInt(String prompt);
    double readDouble(String prompt);
    LocalDate readDate(String prompt);
}
