package hotel.dao.impl;

import hotel.dao.ServiceUsageDao;
import hotel.dao.StayDao;
import hotel.exception.DaoException;
import hotel.model.ServiceUsage;
import hotel.model.Stay;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-реализация {@link StayDao} поверх таблицы {@code stays}.
 * Для гидратации списка использованных услуг проживания использует
 * {@link ServiceUsageDao} (композиция DAO).
 */
public class StayDaoImpl extends AbstractJdbcDao implements StayDao {

    private static final String SQL_INSERT =
            "INSERT INTO stays (guest_name, room_number, check_in_date, planned_checkout_date, actual_checkout_date) "
                    + "VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_SELECT_BY_ID =
            "SELECT id, guest_name, room_number, check_in_date, planned_checkout_date, actual_checkout_date "
                    + "FROM stays WHERE id = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT id, guest_name, room_number, check_in_date, planned_checkout_date, actual_checkout_date "
                    + "FROM stays ORDER BY id";
    private static final String SQL_SELECT_BY_ROOM =
            "SELECT id, guest_name, room_number, check_in_date, planned_checkout_date, actual_checkout_date "
                    + "FROM stays WHERE room_number = ? ORDER BY check_in_date DESC";
    private static final String SQL_SELECT_ACTIVE_BY_ROOM =
            "SELECT id, guest_name, room_number, check_in_date, planned_checkout_date, actual_checkout_date "
                    + "FROM stays WHERE room_number = ? AND actual_checkout_date IS NULL";
    private static final String SQL_UPDATE =
            "UPDATE stays SET guest_name = ?, room_number = ?, check_in_date = ?, "
                    + "planned_checkout_date = ?, actual_checkout_date = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM stays WHERE id = ?";

    private final ServiceUsageDao serviceUsageDao;

    public StayDaoImpl() {
        this(new ServiceUsageDaoImpl());
    }

    public StayDaoImpl(ServiceUsageDao serviceUsageDao) {
        this.serviceUsageDao = serviceUsageDao;
    }

    @Override
    public Stay create(Stay stay) {
        int id = executeInsertReturningId(SQL_INSERT, statement -> {
            statement.setString(1, stay.getGuestName());
            statement.setInt(2, stay.getRoomNumber());
            statement.setDate(3, java.sql.Date.valueOf(stay.getCheckInDate()));
            statement.setDate(4, java.sql.Date.valueOf(stay.getPlannedCheckoutDate()));
            setNullableDate(statement, 5, stay.getActualCheckoutDate());
        }, "Не удалось создать проживание для гостя '" + stay.getGuestName() + "'");
        return new Stay(id, stay.getGuestName(), stay.getRoomNumber(), stay.getCheckInDate(), stay.getPlannedCheckoutDate());
    }

    @Override
    public Optional<Stay> findById(Integer id) {
        return executeQuery(SQL_SELECT_BY_ID,
                statement -> statement.setInt(1, id),
                this::mapSingle,
                "Не удалось найти проживание с id=" + id);
    }

    @Override
    public List<Stay> findAll() {
        return executeQuery(SQL_SELECT_ALL, null, this::mapList, "Не удалось получить список проживаний");
    }

    @Override
    public List<Stay> findByRoomNumber(int roomNumber) {
        return executeQuery(SQL_SELECT_BY_ROOM,
                statement -> statement.setInt(1, roomNumber),
                this::mapList,
                "Не удалось получить историю проживаний номера " + roomNumber);
    }

    @Override
    public Optional<Stay> findActiveByRoomNumber(int roomNumber) {
        return executeQuery(SQL_SELECT_ACTIVE_BY_ROOM,
                statement -> statement.setInt(1, roomNumber),
                this::mapSingle,
                "Не удалось найти активное проживание номера " + roomNumber);
    }

    @Override
    public Stay update(Stay stay) {
        int affected = executeUpdate(SQL_UPDATE, statement -> {
            statement.setString(1, stay.getGuestName());
            statement.setInt(2, stay.getRoomNumber());
            statement.setDate(3, java.sql.Date.valueOf(stay.getCheckInDate()));
            statement.setDate(4, java.sql.Date.valueOf(stay.getPlannedCheckoutDate()));
            setNullableDate(statement, 5, stay.getActualCheckoutDate());
            statement.setInt(6, stay.getId());
        }, "Не удалось обновить проживание с id=" + stay.getId());
        if (affected == 0) {
            throw new DaoException("Проживание с id=" + stay.getId() + " не найдено, обновление невозможно.");
        }
        return stay;
    }

    @Override
    public boolean delete(Integer id) {
        int affected = executeUpdate(SQL_DELETE,
                statement -> statement.setInt(1, id),
                "Не удалось удалить проживание с id=" + id);
        return affected > 0;
    }

    private void setNullableDate(java.sql.PreparedStatement statement, int index, LocalDate date) throws SQLException {
        if (date == null) {
            statement.setNull(index, java.sql.Types.DATE);
        } else {
            statement.setDate(index, java.sql.Date.valueOf(date));
        }
    }

    private Optional<Stay> mapSingle(ResultSet resultSet) throws SQLException {
        return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
    }

    private List<Stay> mapList(ResultSet resultSet) throws SQLException {
        List<Stay> stays = new ArrayList<>();
        while (resultSet.next()) {
            stays.add(mapRow(resultSet));
        }
        return stays;
    }

    private Stay mapRow(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        Stay stay = new Stay(
                id,
                resultSet.getString("guest_name"),
                resultSet.getInt("room_number"),
                resultSet.getDate("check_in_date").toLocalDate(),
                resultSet.getDate("planned_checkout_date").toLocalDate());
        java.sql.Date actualCheckout = resultSet.getDate("actual_checkout_date");
        if (actualCheckout != null) {
            stay.setActualCheckoutDate(actualCheckout.toLocalDate());
        }
        for (ServiceUsage usage : serviceUsageDao.findByStayId(id)) {
            stay.addServiceUsage(usage);
        }
        return stay;
    }
}
