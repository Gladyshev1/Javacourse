package hotel.db;

import hotel.exception.DaoException;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Обеспечивает выполнение нескольких DAO-операций в рамках одной транзакции
 * над единственным соединением, полученным из {@link ConnectionManager}.
 * <p>
 * Работает по схеме: выключить автокоммит -> выполнить переданное действие ->
 * зафиксировать (commit) при успехе или откатить (rollback) при любой ошибке ->
 * восстановить автокоммит. Конкретные DAO-методы, вызываемые внутри действия,
 * не содержат собственной логики commit/rollback - за это целиком отвечает
 * данный класс, что соответствует принципу единственной ответственности.
 */
public final class TransactionManager {

    private TransactionManager() {
    }

    /** Действие, выполняемое в транзакции и возвращающее результат. */
    @FunctionalInterface
    public interface TransactionalAction<R> {
        R execute() throws SQLException;
    }

    /** Действие, выполняемое в транзакции без результата. */
    @FunctionalInterface
    public interface TransactionalVoidAction {
        void execute() throws SQLException;
    }

    public static <R> R executeInTransaction(TransactionalAction<R> action) {
        Connection connection = ConnectionManager.getInstance().getConnection();
        boolean previousAutoCommit = true;
        try {
            previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            R result = action.execute();
            connection.commit();
            return result;
        } catch (SQLException | RuntimeException e) {
            rollbackQuietly(connection);
            throw new DaoException("Ошибка выполнения транзакции, изменения отменены: " + e.getMessage(), e);
        } finally {
            restoreAutoCommitQuietly(connection, previousAutoCommit);
        }
    }

    public static void executeInTransaction(TransactionalVoidAction action) {
        executeInTransaction(() -> {
            action.execute();
            return null;
        });
    }

    private static void rollbackQuietly(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // соединение уже в нерабочем состоянии - откат невозможен, ошибка уже пробрасывается выше
        }
    }

    private static void restoreAutoCommitQuietly(Connection connection, boolean autoCommit) {
        try {
            connection.setAutoCommit(autoCommit);
        } catch (SQLException ignored) {
            // соединение уже в нерабочем состоянии - восстановление режима не критично
        }
    }
}
