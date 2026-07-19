package hotel.dao.impl;

import hotel.db.ConnectionManager;
import hotel.exception.DaoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Общая часть всех JDBC-реализаций DAO: получение единственного соединения
 * из {@link ConnectionManager} и единообразное оборачивание {@link SQLException}
 * в unchecked {@link DaoException}, чтобы верхние слои приложения не зависели
 * от checked-исключений JDBC API (принцип слабого сцепления со слоем данных).
 */
abstract class AbstractJdbcDao {

    /** Возвращает единственное соединение с БД (Singleton). */
    protected final Connection connection() {
        return ConnectionManager.getInstance().getConnection();
    }

    /** Выполняет запрос, читающий данные, оборачивая ошибки в {@link DaoException}. */
    protected final <R> R executeQuery(String sql, StatementBinder binder, ResultSetMapper<R> mapper, String errorMessage) {
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(statement);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapper.map(resultSet);
            }
        } catch (SQLException e) {
            throw new DaoException(errorMessage + ": " + e.getMessage(), e);
        }
    }

    /** Выполняет изменяющий запрос (INSERT/UPDATE/DELETE) без возврата сгенерированных ключей. */
    protected final int executeUpdate(String sql, StatementBinder binder, String errorMessage) {
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(statement);
            }
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException(errorMessage + ": " + e.getMessage(), e);
        }
    }

    /** Выполняет INSERT и возвращает значение сгенерированного первичного ключа. */
    protected final int executeInsertReturningId(String sql, StatementBinder binder, String errorMessage) {
        try (PreparedStatement statement = connection().prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            if (binder != null) {
                binder.bind(statement);
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new DaoException(errorMessage + ": СУБД не вернула сгенерированный идентификатор.");
            }
        } catch (SQLException e) {
            throw new DaoException(errorMessage + ": " + e.getMessage(), e);
        }
    }

    /** Функциональный интерфейс для установки параметров подготовленного запроса. */
    @FunctionalInterface
    protected interface StatementBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }

    /** Функциональный интерфейс для преобразования {@link ResultSet} в объект(ы) домена. */
    @FunctionalInterface
    protected interface ResultSetMapper<R> {
        R map(ResultSet resultSet) throws SQLException;
    }
}
