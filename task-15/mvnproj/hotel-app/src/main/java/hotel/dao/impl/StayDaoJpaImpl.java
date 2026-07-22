package hotel.dao.impl;

import hotel.dao.StayDao;
import hotel.entity.StayEntity;
import hotel.exception.DaoException;
import hotel.jpa.JpaTransactionManager;
import hotel.model.Stay;

import jakarta.persistence.NoResultException;
import jakarta.persistence.NonUniqueResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import java.util.List;
import java.util.Optional;

/**
 * JPA/Hibernate-реализация {@link StayDao} поверх сущности {@link StayEntity}.
 * <p>
 * В отличие от JDBC-реализации ({@code StayDaoImpl}), которой для получения
 * использований услуг проживания требовалась отдельная композиция с
 * {@code ServiceUsageDao}, здесь связанная коллекция {@code serviceUsages}
 * подгружается автоматически самим Hibernate благодаря отображению
 * {@code @OneToMany} в {@link StayEntity} - в этом одно из практических
 * преимуществ ORM перед "голым" JDBC.
 */
public class StayDaoJpaImpl extends AbstractJpaDao implements StayDao {

    private static final String JPQL_SELECT_ALL =
            "select s from StayEntity s order by s.id";
    private static final String JPQL_SELECT_BY_ROOM =
            "select s from StayEntity s where s.roomNumber = :roomNumber order by s.checkInDate desc";

    @Override
    public Stay create(Stay stay) {
        return inTransaction(entityManager -> {
            StayEntity entity = StayEntity.fromDomain(stay);
            entityManager.persist(entity);
            return entity.toDomain();
        }, "Не удалось создать проживание для гостя '" + stay.getGuestName() + "'");
    }

    @Override
    public Optional<Stay> findById(Integer id) {
        return inTransaction(entityManager -> {
            StayEntity entity = entityManager.find(StayEntity.class, id);
            return Optional.ofNullable(entity).map(StayEntity::toDomain);
        }, "Не удалось найти проживание с id=" + id);
    }

    @Override
    public List<Stay> findAll() {
        return inTransaction((JpaTransactionManager.JpaAction<List<Stay>>) entityManager ->
                entityManager.createQuery(JPQL_SELECT_ALL, StayEntity.class)
                        .getResultList().stream()
                        .map(StayEntity::toDomain)
                        .toList(), "Не удалось получить список проживаний");
    }

    @Override
    public List<Stay> findByRoomNumber(int roomNumber) {
        return inTransaction(entityManager -> {
            TypedQuery<StayEntity> query = entityManager.createQuery(JPQL_SELECT_BY_ROOM, StayEntity.class);
            query.setParameter("roomNumber", roomNumber);
            return query.getResultList().stream().map(StayEntity::toDomain).toList();
        }, "Не удалось получить историю проживаний номера " + roomNumber);
    }

    @Override
    public Optional<Stay> findActiveByRoomNumber(int roomNumber) {
        return inTransaction(entityManager -> {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<StayEntity> query = cb.createQuery(StayEntity.class);
            Root<StayEntity> root = query.from(StayEntity.class);
            query.select(root).where(
                    cb.equal(root.get("roomNumber"), roomNumber),
                    cb.isNull(root.get("actualCheckoutDate")));
            try {
                return Optional.of(entityManager.createQuery(query).getSingleResult().toDomain());
            } catch (NoResultException e) {
                return Optional.empty();
            } catch (NonUniqueResultException e) {
                throw new DaoException("Нарушена целостность данных: у номера " + roomNumber
                        + " найдено более одного активного проживания.", e);
            }
        }, "Не удалось найти активное проживание номера " + roomNumber);
    }

    @Override
    public Stay update(Stay stay) {
        return inTransaction(entityManager -> {
            StayEntity entity = entityManager.find(StayEntity.class, stay.getId());
            if (entity == null) {
                throw new DaoException("Проживание с id=" + stay.getId() + " не найдено, обновление невозможно.");
            }
            entity.setGuestName(stay.getGuestName());
            entity.setRoomNumber(stay.getRoomNumber());
            entity.setCheckInDate(stay.getCheckInDate());
            entity.setPlannedCheckoutDate(stay.getPlannedCheckoutDate());
            entity.setActualCheckoutDate(stay.getActualCheckoutDate());
            return entity.toDomain();
        }, "Не удалось обновить проживание с id=" + stay.getId());
    }

    @Override
    public boolean delete(Integer id) {
        return inTransaction(entityManager -> {
            StayEntity entity = entityManager.find(StayEntity.class, id);
            if (entity == null) {
                return false;
            }
            entityManager.remove(entity);
            return true;
        }, "Не удалось удалить проживание с id=" + id);
    }
}
