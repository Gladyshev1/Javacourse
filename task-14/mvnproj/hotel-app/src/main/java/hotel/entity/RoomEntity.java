package hotel.entity;

import hotel.model.Room;
import hotel.model.RoomStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA-сущность, отображающая таблицу {@code rooms} (см. db/ddl.sql).
 * <p>
 * Естественный ключ - номер комнаты ({@link #number}), точно так же, как
 * и в объекте предметной области {@link Room}. Сама сущность используется
 * только внутри JPA/Hibernate-слоя (пакеты {@code hotel.jpa},
 * {@code hotel.dao.impl.*JpaImpl}); наружу (в контроллер, представление)
 * данные всегда возвращаются в виде "чистого" объекта {@link Room} -
 * см. {@link #toDomain()} и {@link #fromDomain(Room)}.
 */
@Entity
@Table(name = "rooms")
public class RoomEntity {

    @Id
    @Column(name = "number", nullable = false)
    private Integer number;

    @Column(name = "price", nullable = false)
    private Double price;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "stars", nullable = false)
    private Integer stars;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RoomStatus status;

    /** Требуется спецификацией JPA: конструктор без аргументов для создания прокси/инстанцирования сущностей. */
    protected RoomEntity() {
    }

    public RoomEntity(Integer number, Double price, Integer capacity, Integer stars, RoomStatus status) {
        this.number = number;
        this.price = price;
        this.capacity = capacity;
        this.stars = stars;
        this.status = status;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Integer getStars() {
        return stars;
    }

    public void setStars(Integer stars) {
        this.stars = stars;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    /** Преобразует JPA-сущность в объект предметной области {@link Room}. */
    public Room toDomain() {
        Room room = new Room(number, price, capacity, stars);
        room.setStatus(status);
        return room;
    }

    /** Создаёт JPA-сущность на основе объекта предметной области {@link Room}. */
    public static RoomEntity fromDomain(Room room) {
        return new RoomEntity(room.getNumber(), room.getPrice(), room.getCapacity(), room.getStars(), room.getStatus());
    }
}
