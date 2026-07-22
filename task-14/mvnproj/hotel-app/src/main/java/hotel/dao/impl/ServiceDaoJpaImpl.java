package hotel.dao.impl;

import hotel.dao.ServiceDao;
import hotel.entity.ServiceEntity;
import hotel.exception.DaoException;
import hotel.jpa.JpaTransactionManager;
import hotel.model.Service;

import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

/**
 * JPA/Hibernate-реализация {@link ServiceDao} поверх сущности {@link ServiceEntity}.
 * Выборки построены на JPQL (HQL) - в отличие от {@link RoomDaoJpaImpl}, где для
 * тех же целей используется Criteria API; задание позволяет комбинировать оба подхода.
 */
public class ServiceDaoJpaImpl extends AbstractJpaDao implements ServiceDao {

    private static final String JPQL_SELECT_ALL =
            "select s from ServiceEntity s order by s.id";
    private static final String JPQL_SELECT_BY_NAME =
            "select s from ServiceEntity s where lower(s.name) = lower(:name)";

    @Override
    public Service create(Service service) {
        return inTransaction(entityManager -> {
            ServiceEntity entity = ServiceEntity.fromDomain(service);
            entityManager.persist(entity);
            return entity.toDomain();
        }, "Не удалось создать услугу '" + service.getName() + "'");
    }

    @Override
    public Optional<Service> findById(Integer id) {
        return inTransaction(entityManager -> {
            ServiceEntity entity = entityManager.find(ServiceEntity.class, id);
            return Optional.ofNullable(entity).map(ServiceEntity::toDomain);
        }, "Не удалось найти услугу с id=" + id);
    }

    @Override
    public Optional<Service> findByName(String name) {
        return inTransaction(entityManager -> {
            TypedQuery<ServiceEntity> query = entityManager.createQuery(JPQL_SELECT_BY_NAME, ServiceEntity.class);
            query.setParameter("name", name);
            try {
                return Optional.of(query.getSingleResult().toDomain());
            } catch (NoResultException e) {
                return Optional.empty();
            }
        }, "Не удалось найти услугу '" + name + "'");
    }


    @Override
    public List<Service> findAll() {
        return inTransaction((JpaTransactionManager.JpaAction<List<Service>>) entityManager ->
                entityManager.createQuery(JPQL_SELECT_ALL, ServiceEntity.class)
                        .getResultList().stream()
                        .map(ServiceEntity::toDomain)
                        .toList(), "Не удалось получить список услуг");
    }

    @Override
    public Service update(Service service) {
        return inTransaction(entityManager -> {
            ServiceEntity entity = entityManager.find(ServiceEntity.class, service.getId());
            if (entity == null) {
                throw new DaoException("Услуга с id=" + service.getId() + " не найдена, обновление невозможно.");
            }
            entity.setName(service.getName());
            entity.setPrice(service.getPrice());
            return entity.toDomain();
        }, "Не удалось обновить услугу с id=" + service.getId());
    }

    @Override
    public boolean delete(Integer id) {
        return inTransaction(entityManager -> {
            ServiceEntity entity = entityManager.find(ServiceEntity.class, id);
            if (entity == null) {
                return false;
            }
            entityManager.remove(entity);
            return true;
        }, "Не удалось удалить услугу с id=" + id);
    }
}
