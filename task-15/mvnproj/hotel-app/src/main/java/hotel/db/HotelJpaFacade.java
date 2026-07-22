package hotel.db;

import hotel.dao.RoomDao;
import hotel.dao.ServiceDao;
import hotel.dao.ServiceUsageDao;
import hotel.dao.StayDao;
import hotel.dao.impl.RoomDaoJpaImpl;
import hotel.dao.impl.ServiceDaoJpaImpl;
import hotel.dao.impl.ServiceUsageDaoJpaImpl;
import hotel.dao.impl.StayDaoJpaImpl;
import hotel.exception.EntityNotFoundException;
import hotel.exception.ValidationException;
import hotel.jpa.JpaTransactionManager;
import hotel.jpa.JpaUtil;
import hotel.model.Room;
import hotel.model.RoomStatus;
import hotel.model.Service;
import hotel.model.ServiceUsage;
import hotel.model.Stay;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Фасад над JPA/Hibernate DAO-слоем (аналог {@link HotelDbFacade}, но поверх
 * JPA-реализаций DAO из {@code hotel.dao.impl.*JpaImpl}). Составные операции
 * предметной области (заселение, выселение, добавление услуги гостю), каждая
 * из которых затрагивает несколько сущностей одновременно, выполняются
 * атомарно - в рамках одной транзакции Hibernate через
 * {@link JpaTransactionManager}.
 * <p>
 * Класс, как и его JDBC-аналог, работает с DAO исключительно через их
 * интерфейсы ({@link RoomDao}, {@link StayDao}, {@link ServiceDao},
 * {@link ServiceUsageDao}), не завися от конкретных JPA-реализаций
 * (слабое сцепление).
 */
public class HotelJpaFacade {

    private final RoomDao roomDao;
    private final ServiceDao serviceDao;
    private final StayDao stayDao;
    private final ServiceUsageDao serviceUsageDao;

    public HotelJpaFacade() {
        this.roomDao = new RoomDaoJpaImpl();
        this.serviceDao = new ServiceDaoJpaImpl();
        this.stayDao = new StayDaoJpaImpl();
        this.serviceUsageDao = new ServiceUsageDaoJpaImpl();
    }

    public HotelJpaFacade(RoomDao roomDao, ServiceDao serviceDao, StayDao stayDao, ServiceUsageDao serviceUsageDao) {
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
     * "занят". Обе операции выполняются в одной транзакции Hibernate - см.
     * {@link JpaTransactionManager}.
     */
    public Stay checkIn(int roomNumber, String guestName, LocalDate checkInDate, LocalDate plannedCheckoutDate) {
        return JpaTransactionManager.executeInTransaction(entityManager -> {
            Room room = roomDao.findById(roomNumber)
                    .orElseThrow(() -> new EntityNotFoundException("Номер " + roomNumber + " не найден."));
            if (room.getStatus() != RoomStatus.FREE) {
                throw new ValidationException("Номер " + roomNumber + " не свободен, заселение невозможно.");
            }
            Stay createdStay = stayDao.create(new Stay(0, guestName, roomNumber, checkInDate, plannedCheckoutDate));
            room.setStatus(RoomStatus.OCCUPIED);
            roomDao.update(room);
            return createdStay;
        }, "Не удалось заселить гостя '" + guestName + "' в номер " + roomNumber);
    }

    /**
     * Выселение гостя: закрывает активное проживание номера (проставляет
     * фактическую дату выселения) и освобождает номер. Обе операции - в
     * одной транзакции.
     */
    public Stay checkOut(int roomNumber, LocalDate actualCheckoutDate) {
        return JpaTransactionManager.executeInTransaction(entityManager -> {
            Room room = roomDao.findById(roomNumber)
                    .orElseThrow(() -> new EntityNotFoundException("Номер " + roomNumber + " не найден."));
            Stay activeStay = stayDao.findActiveByRoomNumber(roomNumber)
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Активное проживание для номера " + roomNumber + " не найдено."));

            activeStay.setActualCheckoutDate(actualCheckoutDate);
            Stay updatedStay = stayDao.update(activeStay);

            room.setStatus(RoomStatus.FREE);
            roomDao.update(room);

            return updatedStay;
        }, "Не удалось выселить гостя из номера " + roomNumber);
    }

    /**
     * Добавляет использование услуги активным постояльцем номера.
     * Поиск активного проживания и вставка использования услуги выполняются
     * в одной транзакции, чтобы исключить гонку с параллельным выселением.
     */
    public ServiceUsage addServiceUsageToGuest(int roomNumber, String serviceName, LocalDate date) {
        return JpaTransactionManager.executeInTransaction(entityManager -> {
            Stay activeStay = stayDao.findActiveByRoomNumber(roomNumber)
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Активное проживание для номера " + roomNumber + " не найдено."));
            Service service = serviceDao.findByName(serviceName)
                    .orElseThrow(() -> new EntityNotFoundException("Услуга '" + serviceName + "' не найдена."));

            ServiceUsage usage = new ServiceUsage(0, service, date);
            return serviceUsageDao.createForStay(usage, activeStay.getId());
        }, "Не удалось добавить услугу '" + serviceName + "' гостю номера " + roomNumber);
    }

    /** Возвращает список свободных номеров. */
    public List<Room> getFreeRooms() {
        return roomDao.findByStatus(RoomStatus.FREE);
    }

    /** Возвращает активное проживание номера (если есть). */
    public Optional<Stay> getActiveStayOfRoom(int roomNumber) {
        return stayDao.findActiveByRoomNumber(roomNumber);
    }

    /** Закрывает {@link jakarta.persistence.EntityManagerFactory}, используемую всеми JPA DAO. Вызывать при завершении приложения. */
    public void shutdown() {
        JpaUtil.shutdown();
    }
}
