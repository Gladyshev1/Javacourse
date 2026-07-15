import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Stay {
    private final String guestName;
    private final int roomNumber;
    private final LocalDate checkInDate;
    private final LocalDate plannedCheckoutDate;
    private LocalDate actualCheckoutDate; // null, пока гость не выселен
    private final List<ServiceUsage> serviceUsages = new ArrayList<>();

    public Stay(String guestName, int roomNumber, LocalDate checkInDate, LocalDate plannedCheckoutDate) {
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.plannedCheckoutDate = plannedCheckoutDate;
        this.actualCheckoutDate = null;
    }

    public String getGuestName() {
        return guestName;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getPlannedCheckoutDate() {
        return plannedCheckoutDate;
    }

    public LocalDate getActualCheckoutDate() {
        return actualCheckoutDate;
    }

    public void setActualCheckoutDate(LocalDate actualCheckoutDate) {
        this.actualCheckoutDate = actualCheckoutDate;
    }

    public boolean isActive() {
        return actualCheckoutDate == null;
    }

    public void addServiceUsage(ServiceUsage usage) {
        serviceUsages.add(usage);
    }

    public List<ServiceUsage> getServiceUsages() {
        return serviceUsages;
    }

    // Количество ночей проживания (для расчёта оплаты)
    public long getNights() {
        LocalDate end = (actualCheckoutDate != null) ? actualCheckoutDate : plannedCheckoutDate;
        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkInDate, end);
        return Math.max(nights, 1);
    }

    @Override
    public String toString() {
        String checkoutInfo = (actualCheckoutDate != null)
                ? "выселен: " + actualCheckoutDate
                : "план. выселение: " + plannedCheckoutDate;
        return "Гость '" + guestName + "', номер " + roomNumber
                + ", заселён: " + checkInDate + ", " + checkoutInfo;
    }
}
