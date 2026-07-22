package hotel.jpa;

import hotel.exception.DaoException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Обеспечивает выполнение одной или нескольких JPA-операций в рамках одной
 * транзакции Hibernate, а также единообразную обработку и логирование ошибок
 * (аналог {@link hotel.db.TransactionManager} из JDBC-слоя, но поверх
 * {@link jakarta.persistence.EntityManager} вместо {@link java.sql.Connection}).
 * <p>
 * Транзакции реентерабельны: если метод вызывается изнутри уже открытой
 * транзакции (например, DAO-метод вызывается из составной операции
 * {@link hotel.db.HotelJpaFacade}), используется тот же самый
 * {@link EntityManager} и та же транзакция - управление commit/rollback
 * остаётся за самым внешним вызовом. Это позволяет как вызывать DAO-методы
 * по отдельности (каждый - в своей короткой транзакции), так и объединять
 * несколько вызовов разных DAO в одну атомарную операцию.
 */
public final class JpaTransactionManager {

    private static final Logger LOGGER = LogManager.getLogger(JpaTransactionManager.class);

    /** {@link EntityManager} текущей (если есть) открытой транзакции для этого потока выполнения. */
    private static final ThreadLocal<EntityManager> CURRENT_EM = new ThreadLocal<>();

    private JpaTransactionManager() {
    }

    /** Действие, выполняемое в транзакции и возвращающее результат. */
    @FunctionalInterface
    public interface JpaAction<R> {
        R execute(EntityManager entityManager);
    }

    /** Действие, выполняемое в транзакции без результата. */
    @FunctionalInterface
    public interface JpaVoidAction {
        void execute(EntityManager entityManager);
    }

    /**
     * Выполняет действие в транзакции и возвращает его результат.
     *
     * @param action       действие, получающее {@link EntityManager} текущей транзакции
     * @param errorMessage сообщение, используемое при логировании и оборачивании ошибки в {@link DaoException}
     */
    public static <R> R executeInTransaction(JpaAction<R> action, String errorMessage) {
        boolean startedEntityManagerHere = CURRENT_EM.get() == null;
        EntityManager entityManager = startedEntityManagerHere ? JpaUtil.createEntityManager() : CURRENT_EM.get();
        if (startedEntityManagerHere) {
            CURRENT_EM.set(entityManager);
        }

        EntityTransaction transaction = entityManager.getTransaction();
        boolean startedTransactionHere = !transaction.isActive();
        try {
            if (startedTransactionHere) {
                transaction.begin();
            }
            R result = action.execute(entityManager);
            if (startedTransactionHere) {
                transaction.commit();
            }
            return result;
        } catch (RuntimeException e) {
            if (startedTransactionHere) {
                rollbackQuietly(transaction);
            }
            // Если ошибка уже была залогирована и обёрнута во вложенном вызове
            // executeInTransaction (реентерабельная транзакция), не дублируем запись
            // в лог и не оборачиваем DaoException повторно - просто пробрасываем дальше,
            // откатив транзакцию на уровне самого внешнего вызова.
            if (e instanceof DaoException) {
                throw e;
            }
            LOGGER.error("{}: {}", errorMessage, e.getMessage(), e);
            throw new DaoException(errorMessage + ": " + e.getMessage(), e);
        } finally {
            if (startedEntityManagerHere) {
                CURRENT_EM.remove();
                entityManager.close();
            }
        }
    }

    /** Выполняет действие без результата в транзакции (см. {@link #executeInTransaction(JpaAction, String)}). */
    public static void executeInTransaction(JpaVoidAction action, String errorMessage) {
        executeInTransaction(entityManager -> {
            action.execute(entityManager);
            return null;
        }, errorMessage);
    }

    private static void rollbackQuietly(EntityTransaction transaction) {
        try {
            if (transaction.isActive()) {
                transaction.rollback();
            }
        } catch (RuntimeException ignored) {
            // транзакция уже в нерабочем состоянии - откат невозможен, ошибка уже пробрасывается выше
        }
    }
}
