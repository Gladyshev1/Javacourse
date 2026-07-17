package hotel.exception;

/**
 * Базовое исключение предметной области приложения "Гостиница".
 * Все специализированные исключения (валидация, поиск сущностей,
 * импорт/экспорт) наследуются от этого класса, что позволяет
 * при необходимости ловить их одним catch-блоком, а при необходимости -
 * различать более специфичные подтипы.
 *
 * Сделано unchecked (наследник RuntimeException), чтобы не засорять
 * сигнатуры методов модели/контроллера конструкцией "throws" на каждом шаге,
 * при этом обработка всё равно является обязательной практикой на уровне View.
 */
public class HotelException extends RuntimeException {

    public HotelException(String message) {
        super(message);
    }

    public HotelException(String message, Throwable cause) {
        super(message, cause);
    }
}
