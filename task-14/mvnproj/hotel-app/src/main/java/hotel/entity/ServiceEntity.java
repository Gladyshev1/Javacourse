package hotel.entity;

import hotel.model.Service;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA-сущность, отображающая таблицу {@code services} (см. db/ddl.sql).
 * Идентификатор генерируется базой данных (колонка {@code id} типа
 * {@code SERIAL}), поэтому используется стратегия {@link GenerationType#IDENTITY}.
 */
@Entity
@Table(name = "services")
public class ServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "price", nullable = false)
    private Double price;

    /** Требуется спецификацией JPA: конструктор без аргументов. */
    protected ServiceEntity() {
    }

    public ServiceEntity(String name, Double price) {
        this.name = name;
        this.price = price;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    /** Преобразует JPA-сущность в объект предметной области {@link Service}. */
    public Service toDomain() {
        return new Service(id, name, price);
    }

    /** Создаёт новую (ещё не сохранённую, без id) JPA-сущность на основе {@link Service}. */
    public static ServiceEntity fromDomain(Service service) {
        return new ServiceEntity(service.getName(), service.getPrice());
    }
}
