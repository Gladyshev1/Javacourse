package hotel.exception;

/**
 * Выбрасывается при проблемах импорта/экспорта данных: недоступный файл,
 * ошибка чтения/записи, неверный формат CSV (несовпадающее количество колонок и т.п.).
 * Как правило оборачивает исходное системное исключение (IOException и др.) через cause.
 */
public class ImportExportException extends HotelException {
    public ImportExportException(String message) {
        super(message);
    }

    public ImportExportException(String message, Throwable cause) {
        super(message, cause);
    }
}
