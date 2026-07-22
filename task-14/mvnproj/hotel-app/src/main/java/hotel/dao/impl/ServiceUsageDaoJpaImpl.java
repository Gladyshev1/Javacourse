package hotel.dao.impl;

import hotel.dao.ServiceUsageDao;
import hotel.entity.ServiceEntity;
import hotel.entity.ServiceUsageEntity;
import hotel.entity.StayEntity;
import hotel.exception.DaoException;
import hotel.exception.EntityNotFoundException;
import hotel.jpa.JpaTransactionManager;
import hotel.model.ServiceUsage;

import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

/**
 * JPA/Hibernate-реализация {@link ServiceUsageDao} поверх сущности
 * {@link ServiceUsageEntity}. Как и в JDBC-реализации, создание записи вне
 * контекста конкретного проживания запрещено - см. {@link #create(ServiceUsage)}
 * и {@link #createForStay(ServiceUsage, int)}.
 */
public class ServiceUsageDaoJpaImpl extends AbstractJpaDao implements ServiceUsageDao {

    private static final String JPQL_SELECT_ALL =
            "select u from ServiceUsageEntity u order by u.id";
    private static final String JPQL_SELECT_BY_STAY_ID =
            "select u from ServiceUsageEntity u where u.stay.id = :stayId order by u.id";

    @Override
    public ServiceUsage create(ServiceUsage usage) {
        throw new DaoException("Использование услуги не может быть создано без привязки к проживанию. "
                + "Используйте метод createForStay(usage, stayId).");
    }

    @Override
    public ServiceUsage createForStay(ServiceUsage usage, int stayId) {
        return inTransaction(entityManager -> {
            StayEntity stay = entityManager.find(StayEntity.class, stayId);
            if (stay == null) {
                throw new EntityNotFoundException("Проживание с id=" + stayId + " не найдено.");
            }
            ServiceEntity service = entityManager.find(ServiceEntity.class, usage.getService().getId());
            if (service == null) {
                throw new EntityNotFoundException("Услуга с id=" + usage.getService().getId() + " не найдена.");
            }
            ServiceUsageEntity entity = ServiceUsageEntity.fromDomain(usage, service);
            stay.addServiceUsage(entity);
            entityManager.persist(entity);
            return entity.toDomain();
        }, "Не удалось создать использование услуги для проживания #" + stayId);
    }

    @Override
    public Optional<ServiceUsage> findById(Integer id) {
        return inTransaction(entityManager -> {
            ServiceUsageEntity entity = entityManager.find(ServiceUsageEntity.class, id);
            return Optional.ofNullable(entity).map(ServiceUsageEntity::toDomain);
        }, "Не удалось найти использование услуги с id=" + id);
    }

    @Override
    public List<ServiceUsage> findAll() {
        return inTransaction((JpaTransactionManager.JpaAction<List<ServiceUsage>>) entityManager ->
                entityManager.createQuery(JPQL_SELECT_ALL, ServiceUsageEntity.class)
                        .getResultList().stream()
                        .map(ServiceUsageEntity::toDomain)
                        .toList(), "Не удалось получить список использований услуг");
    }

    @Override
    public List<ServiceUsage> findByStayId(int stayId) {
        return inTransaction(entityManager -> {
            TypedQuery<ServiceUsageEntity> query =
                    entityManager.createQuery(JPQL_SELECT_BY_STAY_ID, ServiceUsageEntity.class);
            query.setParameter("stayId", stayId);
            return query.getResultList().stream().map(ServiceUsageEntity::toDomain).toList();
        }, "Не удалось получить использования услуг для проживания #" + stayId);
    }

    @Override
    public ServiceUsage update(ServiceUsage usage) {
        return inTransaction(entityManager -> {
            ServiceUsageEntity entity = entityManager.find(ServiceUsageEntity.class, usage.getId());
            if (entity == null) {
                throw new DaoException("Использование услуги с id=" + usage.getId()
                        + " не найдено, обновление невозможно.");
            }
            ServiceEntity service = entityManager.find(ServiceEntity.class, usage.getService().getId());
            if (service == null) {
                throw new EntityNotFoundException("Услуга с id=" + usage.getService().getId() + " не найдена.");
            }
            entity.setService(service);
            entity.setDate(usage.getDate());
            return entity.toDomain();
        }, "Не удалось обновить использование услуги с id=" + usage.getId());
    }

    @Override
    public boolean delete(Integer id) {
        return inTransaction(entityManager -> {
            ServiceUsageEntity entity = entityManager.find(ServiceUsageEntity.class, id);
            if (entity == null) {
                return false;
            }
            entityManager.remove(entity);
            return true;
        }, "Не удалось удалить использование услуги с id=" + id);
    }
}
