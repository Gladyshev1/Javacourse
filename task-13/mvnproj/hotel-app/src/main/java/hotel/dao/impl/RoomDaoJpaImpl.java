package hotel.dao.impl;

import hotel.dao.RoomDao;
import hotel.entity.RoomEntity;
import hotel.exception.DaoException;
import hotel.model.Room;
import hotel.model.RoomStatus;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import java.util.List;
import java.util.Optional;

/**
 * JPA/Hibernate-реализация {@link RoomDao} поверх сущности {@link RoomEntity}.
 * Выборка всех номеров и номеров по статусу выполнена через Criteria API -
 * это демонстрирует типобезопасное (без "магических строк" HQL) построение
 * запросов средствами JPA.
 */
public class RoomDaoJpaImpl extends AbstractJpaDao implements RoomDao {

    @Override
    public Room create(Room room) {
        return inTransaction(entityManager -> {
            RoomEntity entity = RoomEntity.fromDomain(room);
            entityManager.persist(entity);
            return entity.toDomain();
        }, "Не удалось создать номер " + room.getNumber());
    }

    @Override
    public Optional<Room> findById(Integer number) {
        return inTransaction(entityManager -> {
            RoomEntity entity = entityManager.find(RoomEntity.class, number);
            return Optional.ofNullable(entity).map(RoomEntity::toDomain);
        }, "Не удалось найти номер " + number);
    }

    @Override
    public List<Room> findAll() {
        return inTransaction(entityManager -> {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<RoomEntity> query = cb.createQuery(RoomEntity.class);
            Root<RoomEntity> root = query.from(RoomEntity.class);
            query.select(root).orderBy(cb.asc(root.get("number")));
            return entityManager.createQuery(query).getResultList().stream()
                    .map(RoomEntity::toDomain)
                    .toList();
        }, "Не удалось получить список номеров");
    }

    @Override
    public List<Room> findByStatus(RoomStatus status) {
        return inTransaction(entityManager -> {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<RoomEntity> query = cb.createQuery(RoomEntity.class);
            Root<RoomEntity> root = query.from(RoomEntity.class);
            query.select(root)
                    .where(cb.equal(root.get("status"), status))
                    .orderBy(cb.asc(root.get("number")));
            return entityManager.createQuery(query).getResultList().stream()
                    .map(RoomEntity::toDomain)
                    .toList();
        }, "Не удалось получить номера со статусом " + status);
    }

    @Override
    public Room update(Room room) {
        return inTransaction(entityManager -> {
            RoomEntity entity = entityManager.find(RoomEntity.class, room.getNumber());
            if (entity == null) {
                throw new DaoException("Номер " + room.getNumber() + " не найден, обновление невозможно.");
            }
            entity.setPrice(room.getPrice());
            entity.setCapacity(room.getCapacity());
            entity.setStars(room.getStars());
            entity.setStatus(room.getStatus());
            return entity.toDomain();
        }, "Не удалось обновить номер " + room.getNumber());
    }

    @Override
    public boolean delete(Integer number) {
        return inTransaction(entityManager -> {
            RoomEntity entity = entityManager.find(RoomEntity.class, number);
            if (entity == null) {
                return false;
            }
            entityManager.remove(entity);
            return true;
        }, "Не удалось удалить номер " + number);
    }
}
