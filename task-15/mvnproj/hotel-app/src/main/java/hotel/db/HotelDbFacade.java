package hotel.db;

import hotel.dao.RoomDao;
import hotel.dao.ServiceDao;
import hotel.dao.ServiceUsageDao;
import hotel.dao.StayDao;
import hotel.dao.impl.RoomDaoImpl;
import hotel.dao.impl.ServiceDaoImpl;
import hotel.dao.impl.ServiceUsageDaoImpl;
import hotel.dao.impl.StayDaoImpl;
import hotel.exception.DaoException;
import hotel.exception.EntityNotFoundException;
import hotel.exception.ValidationException;
import hotel.model.Room;
import hotel.model.RoomStatus;
import hotel.model.Service;
import hotel.model.ServiceUsage;
import hotel.model.Stay;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Фасад над JDBC DAO-слоем, реализующий составные операции предметной
 * области (заселение, выселение, добавление услуги гостю), каждая из
 * которых требует изменения нескольких таблиц одновременно и поэтому
 * выполняется атомарно - в рамках одной транзакции через
 * {@link TransactionManager}.
 * <p>
 * Класс демонстрирует слабое сцепление: он работает с DAO исключительно
 * через их интерфейсы ({@link RoomDao}, {@link StayDao}, {@link ServiceDao},
 * {@link ServiceUsageDao}), не завися от конкретных JDBC-реализаций.
 */
public class HotelDbFacade {

    private final RoomDao roomDao;
    private final ServiceDao serviceDao;
    private final StayDao stayDao;
    private final ServiceUsageDao serviceUsageDao;

    public HotelDbFacade() {
        this.roomDao = new RoomDaoImpl();
        this.serviceDao = new ServiceDaoImpl();
        this.serviceUsageDao = new ServiceUsageDaoImpl(serviceDao);
        this.stayDao = new StayDaoImpl(serviceUsageDao);
    }

    public HotelDbFacade(RoomDao roomDao, ServiceDao serviceDao, StayDao stayDao, ServiceUsageDao serviceUsageDao) {
        this.roomDao = roomDao;
        this.serviceDao = serviceDao;
        this.stayDao = stayDao;
        this.serviceUsageDao = serviceUsageDao;
    }

    public RoomDao rooms() {
        return roomDao;
    }

    public ServiceDao services() {
        return serviceDao;
    }

    public StayDao stays() {
        return stayDao;
    }

    public ServiceUsageDao serviceUsages() {
        return serviceUsageDao;
    }

    /**
     * Заселение гостя: создаёт запись о проживании и переводит номер в статус
     * "занят". Обе операции выполняются в одной транзакции - если что-то пойдёт
     * не так (например, конкурентное изменение номера), ни одна из них не
     * должна быть применена частично.
     */
    public Stay checkIn(int roomNumber, String guestName, LocalDate checkInDate, LocalDate plannedCheckoutDate) {
        return TransactionManager.executeInTransaction(() -> {
            Room room = roomDao.findById(roomNumber)
                    .orElseThrow(() -> new EntityNotFoundException("Номер " + roomNumber + " не найден."));
            if (room.getStatus() != RoomStatus.FREE) {
                throw new ValidationException("Номер " + roomNumber + " не свободен, заселение невозможно.");
            }
            Stay createdStay = stayDao.create(new Stay(0, guestName, roomNumber, checkInDate, plannedCheckoutDate));
            room.setStatus(RoomStatus.OCCUPIED);
            roomDao.update(room);
            return createdStay;
        });
    }

    /**
     * Выселение гостя: закрывает активное проживание номера (проставляет
     * фактическую дату выселения) и освобождает номер. Обе операции - в
     * одной транзакции.
     */
    public Stay checkOut(int roomNumber, LocalDate actualCheckoutDate) {
        return TransactionManager.executeInTransaction(() -> {
            Room room = roomDao.findById(roomNumber)
                    .orElseThrow(() -> new EntityNotFoundException("Номер " + roomNumber + " не найден."));
            Stay activeStay = stayDao.findActiveByRoomNumber(roomNumber)
                    .orElseThrow(() -> new EntityNotFoundException("Активное проживание для номера " + roomNumber + " не найдено."));

            activeStay.setActualCheckoutDate(actualCheckoutDate);
            Stay updatedStay = stayDao.update(activeStay);

            room.setStatus(RoomStatus.FREE);
            roomDao.update(room);

            return updatedStay;
        });
    }

    /**
     * Добавляет использование услуги активным постояльцем номера.
     * Поиск активного проживания и вставка использования услуги выполняются
     * в одной транзакции, чтобы исключить гонку с параллельным выселением.
     */
    public ServiceUsage addServiceUsageToGuest(int roomNumber, String serviceName, LocalDate date) {
        return TransactionManager.executeInTransaction(() -> {
            Stay activeStay = stayDao.findActiveByRoomNumber(roomNumber)
                    .orElseThrow(() -> new EntityNotFoundException("Активное проживание для номера " + roomNumber + " не найдено."));
            Service service = serviceDao.findByName(serviceName)
                    .orElseThrow(() -> new EntityNotFoundException("Услуга '" + serviceName + "' не найдена."));

            ServiceUsage usage = new ServiceUsage(0, service, date);
            return serviceUsageDao.createForStay(usage, activeStay.getId());
        });
    }

    /** Возвращает список свободных номеров. */
    public List<Room> getFreeRooms() {
        return roomDao.findByStatus(RoomStatus.FREE);
    }

    /** Возвращает детальную информацию о номере вместе с его активным проживанием (если есть). */
    public Optional<Stay> getActiveStayOfRoom(int roomNumber) {
        return stayDao.findActiveByRoomNumber(roomNumber);
    }

    /** Закрывает единственное соединение с БД, используемое всеми DAO. Вызывать при завершении приложения. */
    public void shutdown() {
        try {
            ConnectionManager.getInstance().closeConnection();
        } catch (DaoException e) {
            // при завершении работы приложения ошибку закрытия соединения достаточно залогировать
            System.out.println("Предупреждение: " + e.getMessage());
        }
    }
}
