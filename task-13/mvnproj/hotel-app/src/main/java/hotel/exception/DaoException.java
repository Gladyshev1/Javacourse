package hotel.exception;

/**
 * Выбрасывается уровнем DAO при любых ошибках взаимодействия с базой данных
 * (недоступность соединения, нарушение ограничений целостности, синтаксические
 * ошибки SQL и т.п.). Как правило оборачивает исходное {@link java.sql.SQLException}
 * через cause, чтобы верхние слои приложения (контроллер, view) не были
 * привязаны к JDBC API и могли ловить единый unchecked-тип исключения наравне
 * с остальными исключениями предметной области.
 */
public class DaoException extends HotelException {

    public DaoException(String message) {
        super(message);
    }

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
