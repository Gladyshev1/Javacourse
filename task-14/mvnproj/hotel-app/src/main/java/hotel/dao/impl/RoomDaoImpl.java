package hotel.dao.impl;

import hotel.dao.RoomDao;
import hotel.exception.DaoException;
import hotel.model.Room;
import hotel.model.RoomStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC-реализация {@link RoomDao} поверх таблицы {@code rooms}. */
public class RoomDaoImpl extends AbstractJdbcDao implements RoomDao {

    private static final String SQL_INSERT =
            "INSERT INTO rooms (number, price, capacity, stars, status) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_SELECT_BY_NUMBER =
            "SELECT number, price, capacity, stars, status FROM rooms WHERE number = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT number, price, capacity, stars, status FROM rooms ORDER BY number";
    private static final String SQL_SELECT_BY_STATUS =
            "SELECT number, price, capacity, stars, status FROM rooms WHERE status = ? ORDER BY number";
    private static final String SQL_UPDATE =
            "UPDATE rooms SET price = ?, capacity = ?, stars = ?, status = ? WHERE number = ?";
    private static final String SQL_DELETE =
            "DELETE FROM rooms WHERE number = ?";

    @Override
    public Room create(Room room) {
        executeUpdate(SQL_INSERT, statement -> {
            statement.setInt(1, room.getNumber());
            statement.setDouble(2, room.getPrice());
            statement.setInt(3, room.getCapacity());
            statement.setInt(4, room.getStars());
            statement.setString(5, room.getStatus().name());
        }, "Не удалось создать номер " + room.getNumber());
        return room;
    }

    @Override
    public Optional<Room> findById(Integer number) {
        return executeQuery(SQL_SELECT_BY_NUMBER,
                statement -> statement.setInt(1, number),
                this::mapSingle,
                "Не удалось найти номер " + number);
    }

    @Override
    public List<Room> findAll() {
        return executeQuery(SQL_SELECT_ALL, null, this::mapList, "Не удалось получить список номеров");
    }

    @Override
    public List<Room> findByStatus(RoomStatus status) {
        return executeQuery(SQL_SELECT_BY_STATUS,
                statement -> statement.setString(1, status.name()),
                this::mapList,
                "Не удалось получить номера со статусом " + status);
    }

    @Override
    public Room update(Room room) {
        int affected = executeUpdate(SQL_UPDATE, statement -> {
            statement.setDouble(1, room.getPrice());
            statement.setInt(2, room.getCapacity());
            statement.setInt(3, room.getStars());
            statement.setString(4, room.getStatus().name());
            statement.setInt(5, room.getNumber());
        }, "Не удалось обновить номер " + room.getNumber());
        if (affected == 0) {
            throw new DaoException("Номер " + room.getNumber() + " не найден, обновление невозможно.");
        }
        return room;
    }

    @Override
    public boolean delete(Integer number) {
        int affected = executeUpdate(SQL_DELETE,
                statement -> statement.setInt(1, number),
                "Не удалось удалить номер " + number);
        return affected > 0;
    }

    private Optional<Room> mapSingle(ResultSet resultSet) throws SQLException {
        return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
    }

    private List<Room> mapList(ResultSet resultSet) throws SQLException {
        List<Room> rooms = new ArrayList<>();
        while (resultSet.next()) {
            rooms.add(mapRow(resultSet));
        }
        return rooms;
    }

    private Room mapRow(ResultSet resultSet) throws SQLException {
        Room room = new Room(
                resultSet.getInt("number"),
                resultSet.getDouble("price"),
                resultSet.getInt("capacity"),
                resultSet.getInt("stars"));
        room.setStatus(RoomStatus.valueOf(resultSet.getString("status")));
        return room;
    }
}
