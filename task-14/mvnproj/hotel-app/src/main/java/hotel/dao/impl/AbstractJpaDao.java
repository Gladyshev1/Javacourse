package hotel.dao.impl;

import hotel.jpa.JpaTransactionManager;

/**
 * Общая часть всех JPA/Hibernate-реализаций DAO: делегирует выполнение
 * каждой операции {@link JpaTransactionManager}, который открывает (или
 * переиспользует уже открытую) транзакцию и единообразно оборачивает любые
 * ошибки в {@link hotel.exception.DaoException}, попутно логируя их
 * (аналог {@link AbstractJdbcDao} из JDBC-слоя, но поверх JPA API вместо
 * "голого" JDBC).
 */
abstract class AbstractJpaDao {

    /** Выполняет действие в транзакции и возвращает его результат (см. {@link JpaTransactionManager}). */
    protected final <R> R inTransaction(JpaTransactionManager.JpaAction<R> action, String errorMessage) {
        return JpaTransactionManager.executeInTransaction(action, errorMessage);
    }

    /** Выполняет действие в транзакции без результата (см. {@link JpaTransactionManager}). */
    protected final void inTransaction(JpaTransactionManager.JpaVoidAction action, String errorMessage) {
        JpaTransactionManager.executeInTransaction(action, errorMessage);
    }
}
