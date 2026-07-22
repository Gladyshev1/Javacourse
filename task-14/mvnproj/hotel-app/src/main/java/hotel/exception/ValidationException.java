package hotel.exception;

/**
 * Выбрасывается, когда переданные пользователем или считанные из файла данные
 * нарушают бизнес-правила (отрицательная цена, некорректный диапазон дат,
 * дублирующийся идентификатор и т.п.).
 */
public class ValidationException extends HotelException {
    public ValidationException(String message) {
        super(message);
    }
}
