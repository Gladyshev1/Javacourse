package hotel.entity;

import hotel.model.Stay;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA-сущность, отображающая таблицу {@code stays} (см. db/ddl.sql).
 * <p>
 * Связана с {@link ServiceUsageEntity} отношением "один ко многим"
 * (одно проживание - несколько использований услуг). Связь двунаправленная,
 * владеющая сторона - {@link ServiceUsageEntity} (там находится внешний ключ
 * {@code stay_id}), поэтому здесь используется {@code mappedBy}.
 * {@code cascade = ALL} и {@code orphanRemoval = true} отражают то, что
 * использования услуг в предметной области не существуют отдельно от
 * проживания, к которому относятся (см. {@code Stay.addServiceUsage}
 * в объектной модели).
 */
@Entity
@Table(name = "stays")
public class StayEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "guest_name", nullable = false, length = 200)
    private String guestName;

    @Column(name = "room_number", nullable = false)
    private Integer roomNumber;

    @Column(name = "check_in_date", nullable = false)
    private LocalDate checkInDate;

    @Column(name = "planned_checkout_date", nullable = false)
    private LocalDate plannedCheckoutDate;

    @Column(name = "actual_checkout_date")
    private LocalDate actualCheckoutDate;

    @OneToMany(mappedBy = "stay", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private List<ServiceUsageEntity> serviceUsages = new ArrayList<>();

    /** Требуется спецификацией JPA: конструктор без аргументов. */
    protected StayEntity() {
    }

    public StayEntity(String guestName, Integer roomNumber, LocalDate checkInDate,
                       LocalDate plannedCheckoutDate, LocalDate actualCheckoutDate) {
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.plannedCheckoutDate = plannedCheckoutDate;
        this.actualCheckoutDate = actualCheckoutDate;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public Integer getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(Integer roomNumber) {
        this.roomNumber = roomNumber;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public LocalDate getPlannedCheckoutDate() {
        return plannedCheckoutDate;
    }

    public void setPlannedCheckoutDate(LocalDate plannedCheckoutDate) {
        this.plannedCheckoutDate = plannedCheckoutDate;
    }

    public LocalDate getActualCheckoutDate() {
        return actualCheckoutDate;
    }

    public void setActualCheckoutDate(LocalDate actualCheckoutDate) {
        this.actualCheckoutDate = actualCheckoutDate;
    }

    public List<ServiceUsageEntity> getServiceUsages() {
        return serviceUsages;
    }

    /** Добавляет использование услуги, поддерживая согласованность обеих сторон связи. */
    public void addServiceUsage(ServiceUsageEntity usage) {
        serviceUsages.add(usage);
        usage.setStay(this);
    }

    /** Преобразует JPA-сущность (вместе со связанными использованиями услуг) в объект {@link Stay}. */
    public Stay toDomain() {
        Stay stay = new Stay(id, guestName, roomNumber, checkInDate, plannedCheckoutDate);
        stay.setActualCheckoutDate(actualCheckoutDate);
        for (ServiceUsageEntity usageEntity : serviceUsages) {
            stay.addServiceUsage(usageEntity.toDomain());
        }
        return stay;
    }

    /** Создаёт новую (ещё не сохранённую, без id и без использований услуг) JPA-сущность на основе {@link Stay}. */
    public static StayEntity fromDomain(Stay stay) {
        return new StayEntity(stay.getGuestName(), stay.getRoomNumber(),
                stay.getCheckInDate(), stay.getPlannedCheckoutDate(), stay.getActualCheckoutDate());
    }
}
