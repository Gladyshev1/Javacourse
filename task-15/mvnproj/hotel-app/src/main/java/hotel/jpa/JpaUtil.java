package hotel.jpa;

import hotel.exception.DaoException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Единая точка доступа к JPA/Hibernate внутри приложения.
 * <p>
 * {@link EntityManagerFactory} - тяжеловесный и потокобезопасный объект,
 * поэтому он создаётся один раз на всё приложение (Singleton) на основе
 * persistence unit-а {@code hotelPU}, описанного в
 * {@code META-INF/persistence.xml}. Каждая DAO-операция получает от
 * фабрики свой собственный (лёгкий, не потокобезопасный) {@link EntityManager}
 * через {@link #createEntityManager()} и обязана закрыть его после
 * использования - это делают JPA-реализации DAO (пакет
 * {@code hotel.dao.impl}, классы {@code *JpaImpl}) и
 * {@link JpaTransactionManager}.
 */
public final class JpaUtil {

    private static final Logger LOGGER = LogManager.getLogger(JpaUtil.class);

    /** Имя persistence unit-а, объявленное в META-INF/persistence.xml. */
    private static final String PERSISTENCE_UNIT_NAME = "hotelPU";

    private static final class Holder {
        private static final EntityManagerFactory FACTORY = createFactory();
    }

    private JpaUtil() {
    }

    /** Возвращает единственную на всё приложение фабрику {@link EntityManagerFactory}. */
    public static EntityManagerFactory getEntityManagerFactory() {
        return Holder.FACTORY;
    }

    /** Создаёт новый {@link EntityManager} для одной DAO-операции или транзакции. */
    public static EntityManager createEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    /** Закрывает фабрику {@link EntityManagerFactory}. Вызывать при завершении приложения. */
    public static synchronized void shutdown() {
        if (Holder.FACTORY.isOpen()) {
            Holder.FACTORY.close();
        }
    }

    private static EntityManagerFactory createFactory() {
        try {
            return Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        } catch (RuntimeException e) {
            LOGGER.error("Не удалось инициализировать JPA (persistence unit '{}'): {}",
                    PERSISTENCE_UNIT_NAME, e.getMessage(), e);
            throw new DaoException("Не удалось инициализировать JPA/Hibernate: " + e.getMessage(), e);
        }
    }
}
