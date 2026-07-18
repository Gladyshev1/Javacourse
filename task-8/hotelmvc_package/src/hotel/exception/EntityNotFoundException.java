package hotel.exception;

/**
 * Выбрасывается, когда запрошенная сущность (номер, услуга, проживание) не найдена -
 * в частности, при попытке автоматически связать импортируемые объекты
 * (например, найти номер или услугу по указанному в CSV идентификатору).
 */
public class EntityNotFoundException extends HotelException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
