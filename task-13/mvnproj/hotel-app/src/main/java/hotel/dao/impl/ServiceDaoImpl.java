package hotel.dao.impl;

import hotel.dao.ServiceDao;
import hotel.exception.DaoException;
import hotel.model.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC-реализация {@link ServiceDao} поверх таблицы {@code services}. */
public class ServiceDaoImpl extends AbstractJdbcDao implements ServiceDao {

    private static final String SQL_INSERT =
            "INSERT INTO services (name, price) VALUES (?, ?)";
    private static final String SQL_SELECT_BY_ID =
            "SELECT id, name, price FROM services WHERE id = ?";
    private static final String SQL_SELECT_BY_NAME =
            "SELECT id, name, price FROM services WHERE lower(name) = lower(?)";
    private static final String SQL_SELECT_ALL =
            "SELECT id, name, price FROM services ORDER BY id";
    private static final String SQL_UPDATE =
            "UPDATE services SET name = ?, price = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM services WHERE id = ?";

    @Override
    public Service create(Service service) {
        int id = executeInsertReturningId(SQL_INSERT, statement -> {
            statement.setString(1, service.getName());
            statement.setDouble(2, service.getPrice());
        }, "Не удалось создать услугу '" + service.getName() + "'");
        return new Service(id, service.getName(), service.getPrice());
    }

    @Override
    public Optional<Service> findById(Integer id) {
        return executeQuery(SQL_SELECT_BY_ID,
                statement -> statement.setInt(1, id),
                this::mapSingle,
                "Не удалось найти услугу с id=" + id);
    }

    @Override
    public Optional<Service> findByName(String name) {
        return executeQuery(SQL_SELECT_BY_NAME,
                statement -> statement.setString(1, name),
                this::mapSingle,
                "Не удалось найти услугу '" + name + "'");
    }

    @Override
    public List<Service> findAll() {
        return executeQuery(SQL_SELECT_ALL, null, this::mapList, "Не удалось получить список услуг");
    }

    @Override
    public Service update(Service service) {
        int affected = executeUpdate(SQL_UPDATE, statement -> {
            statement.setString(1, service.getName());
            statement.setDouble(2, service.getPrice());
            statement.setInt(3, service.getId());
        }, "Не удалось обновить услугу с id=" + service.getId());
        if (affected == 0) {
            throw new DaoException("Услуга с id=" + service.getId() + " не найдена, обновление невозможно.");
        }
        return service;
    }

    @Override
    public boolean delete(Integer id) {
        int affected = executeUpdate(SQL_DELETE,
                statement -> statement.setInt(1, id),
                "Не удалось удалить услугу с id=" + id);
        return affected > 0;
    }

    private Optional<Service> mapSingle(ResultSet resultSet) throws SQLException {
        return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
    }

    private List<Service> mapList(ResultSet resultSet) throws SQLException {
        List<Service> services = new ArrayList<>();
        while (resultSet.next()) {
            services.add(mapRow(resultSet));
        }
        return services;
    }

    private Service mapRow(ResultSet resultSet) throws SQLException {
        return new Service(resultSet.getInt("id"), resultSet.getString("name"), resultSet.getDouble("price"));
    }
}
