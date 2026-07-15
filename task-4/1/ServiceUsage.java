import java.time.LocalDate;

public class ServiceUsage {
    private final Service service;
    private final LocalDate date;

    public ServiceUsage(Service service, LocalDate date) {
        this.service = service;
        this.date = date;
    }

    public Service getService() {
        return service;
    }

    public LocalDate getDate() {
        return date;
    }

    @Override
    public String toString() {
        return service.getName() + " (" + service.getPrice() + " руб.), дата: " + date;
    }
}
