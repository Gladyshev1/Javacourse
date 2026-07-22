package hotel.dao;

import hotel.model.Room;
import hotel.model.RoomStatus;

import java.util.List;

/** DAO для сущности {@link Room}. Идентификатор - номер комнаты (Integer). */
public interface RoomDao extends GenericDao<Room, Integer> {

    /** Возвращает все номера с указанным статусом. */
    List<Room> findByStatus(RoomStatus status);
}
