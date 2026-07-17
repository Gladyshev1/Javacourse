package hotel.model;

import java.time.LocalDate;

public class ServiceUsage {
    private final int id;
    private Service service;
    private LocalDate date;

    public ServiceUsage(int id, Service service, LocalDate date) {
        this.id = id;
        this.service = service;
        this.date = date;
    }

    public int getId() { return id; }
    public Service getService() { return service; }
    public void setService(Service service) { this.service = service; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    @Override
    public String toString() {
        return "Услуга-использование #" + id + ": " + service.getName() + " (" + service.getPrice() + " руб.), дата: " + date;
    }
}
