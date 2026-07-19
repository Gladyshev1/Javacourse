package hotel.dao;

import hotel.model.Stay;

import java.util.List;
import java.util.Optional;

/** DAO для сущности {@link Stay}. Идентификатор - id (Integer). */
public interface StayDao extends GenericDao<Stay, Integer> {

    /** Возвращает всю историю проживаний для данного номера. */
    List<Stay> findByRoomNumber(int roomNumber);

    /** Возвращает активное (незавершённое) проживание для данного номера, если оно есть. */
    Optional<Stay> findActiveByRoomNumber(int roomNumber);
}
