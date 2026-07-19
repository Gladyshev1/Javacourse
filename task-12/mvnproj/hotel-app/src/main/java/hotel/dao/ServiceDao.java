package hotel.dao;

import hotel.model.Service;

import java.util.Optional;

/** DAO для сущности {@link Service}. Идентификатор - id (Integer). */
public interface ServiceDao extends GenericDao<Service, Integer> {

    /** Ищет услугу по названию (без учёта регистра). */
    Optional<Service> findByName(String name);
}
