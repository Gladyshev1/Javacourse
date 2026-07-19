package hotel.dao.impl;

import hotel.dao.ServiceDao;
import hotel.dao.ServiceUsageDao;
import hotel.exception.DaoException;
import hotel.model.Service;
import hotel.model.ServiceUsage;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-реализация {@link ServiceUsageDao} поверх таблицы {@code service_usages}.
 * Для гидратации связанного объекта {@link Service} использует {@link ServiceDao}
 * (композиция DAO вместо дублирования логики выборки услуги).
 */
public class ServiceUsageDaoImpl extends AbstractJdbcDao implements ServiceUsageDao {

    private static final String SQL_INSERT =
            "INSERT INTO service_usages (stay_id, service_id, usage_date) VALUES (?, ?, ?)";
    private static final String SQL_SELECT_BY_ID =
            "SELECT id, service_id, usage_date FROM service_usages WHERE id = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT id, service_id, usage_date FROM service_usages ORDER BY id";
    private static final String SQL_SELECT_BY_STAY_ID =
            "SELECT id, service_id, usage_date FROM service_usages WHERE stay_id = ? ORDER BY id";
    private static final String SQL_UPDATE =
            "UPDATE service_usages SET service_id = ?, usage_date = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM service_usages WHERE id = ?";

    private final ServiceDao serviceDao;

    public ServiceUsageDaoImpl() {
        this(new ServiceDaoImpl());
    }

    public ServiceUsageDaoImpl(ServiceDao serviceDao) {
        this.serviceDao = serviceDao;
    }

    @Override
    public ServiceUsage create(ServiceUsage usage) {
        throw new DaoException("Использование услуги не может быть создано без привязки к проживанию. "
                + "Используйте метод createForStay(usage, stayId).");
    }

    @Override
    public ServiceUsage createForStay(ServiceUsage usage, int stayId) {
        int id = executeInsertReturningId(SQL_INSERT, statement -> {
            statement.setInt(1, stayId);
            statement.setInt(2, usage.getService().getId());
            statement.setDate(3, java.sql.Date.valueOf(usage.getDate()));
        }, "Не удалось создать использование услуги для проживания #" + stayId);
        return new ServiceUsage(id, usage.getService(), usage.getDate());
    }

    @Override
    public Optional<ServiceUsage> findById(Integer id) {
        return executeQuery(SQL_SELECT_BY_ID,
                statement -> statement.setInt(1, id),
                this::mapSingle,
                "Не удалось найти использование услуги с id=" + id);
    }

    @Override
    public List<ServiceUsage> findAll() {
        return executeQuery(SQL_SELECT_ALL, null, this::mapList, "Не удалось получить список использований услуг");
    }

    @Override
    public List<ServiceUsage> findByStayId(int stayId) {
        return executeQuery(SQL_SELECT_BY_STAY_ID,
                statement -> statement.setInt(1, stayId),
                this::mapList,
                "Не удалось получить использования услуг для проживания #" + stayId);
    }

    @Override
    public ServiceUsage update(ServiceUsage usage) {
        int affected = executeUpdate(SQL_UPDATE, statement -> {
            statement.setInt(1, usage.getService().getId());
            statement.setDate(2, java.sql.Date.valueOf(usage.getDate()));
            statement.setInt(3, usage.getId());
        }, "Не удалось обновить использование услуги с id=" + usage.getId());
        if (affected == 0) {
            throw new DaoException("Использование услуги с id=" + usage.getId() + " не найдено, обновление невозможно.");
        }
        return usage;
    }

    @Override
    public boolean delete(Integer id) {
        int affected = executeUpdate(SQL_DELETE,
                statement -> statement.setInt(1, id),
                "Не удалось удалить использование услуги с id=" + id);
        return affected > 0;
    }

    private Optional<ServiceUsage> mapSingle(ResultSet resultSet) throws SQLException {
        return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
    }

    private List<ServiceUsage> mapList(ResultSet resultSet) throws SQLException {
        List<ServiceUsage> usages = new ArrayList<>();
        while (resultSet.next()) {
            usages.add(mapRow(resultSet));
        }
        return usages;
    }

    private ServiceUsage mapRow(ResultSet resultSet) throws SQLException {
        int usageId = resultSet.getInt("id");
        int serviceId = resultSet.getInt("service_id");
        Service service = serviceDao.findById(serviceId)
                .orElseThrow(() -> new DaoException("Нарушена целостность данных: услуга с id=" + serviceId
                        + " не найдена для использования #" + usageId + "."));
        LocalDate date = resultSet.getDate("usage_date").toLocalDate();
        return new ServiceUsage(usageId, service, date);
    }
}
