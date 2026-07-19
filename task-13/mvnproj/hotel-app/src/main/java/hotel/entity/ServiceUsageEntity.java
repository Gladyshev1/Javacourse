package hotel.entity;

import hotel.model.ServiceUsage;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * JPA-сущность, отображающая таблицу {@code service_usages} (см. db/ddl.sql).
 * Владеющая сторона связей с {@link StayEntity} (поле {@link #stay}) и
 * {@link ServiceEntity} (поле {@link #service}) - именно здесь находятся
 * внешние ключи {@code stay_id} и {@code service_id}.
 */
@Entity
@Table(name = "service_usages")
public class ServiceUsageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stay_id", nullable = false)
    private StayEntity stay;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceEntity service;

    @Column(name = "usage_date", nullable = false)
    private LocalDate date;

    /** Требуется спецификацией JPA: конструктор без аргументов. */
    protected ServiceUsageEntity() {
    }

    public ServiceUsageEntity(ServiceEntity service, LocalDate date) {
        this.service = service;
        this.date = date;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public StayEntity getStay() {
        return stay;
    }

    public void setStay(StayEntity stay) {
        this.stay = stay;
    }

    public ServiceEntity getService() {
        return service;
    }

    public void setService(ServiceEntity service) {
        this.service = service;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    /** Преобразует JPA-сущность в объект предметной области {@link ServiceUsage}. */
    public ServiceUsage toDomain() {
        return new ServiceUsage(id, service.toDomain(), date);
    }

    /** Создаёт новую (ещё не сохранённую, без id) JPA-сущность на основе {@link ServiceUsage}. */
    public static ServiceUsageEntity fromDomain(ServiceUsage usage, ServiceEntity serviceEntity) {
        return new ServiceUsageEntity(serviceEntity, usage.getDate());
    }
}
