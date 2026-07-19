package hotel.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Stay implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private String guestName;
    private int roomNumber;
    private LocalDate checkInDate;
    private LocalDate plannedCheckoutDate;
    private LocalDate actualCheckoutDate;
    private final List<ServiceUsage> serviceUsages = new ArrayList<>();

    public Stay(int id, String guestName, int roomNumber, LocalDate checkInDate, LocalDate plannedCheckoutDate) {
        this.id = id;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.plannedCheckoutDate = plannedCheckoutDate;
        this.actualCheckoutDate = null;
    }

    public int getId() {
        return id;
    }
    public String getGuestName() {
        return guestName;
    }
    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }
    public int getRoomNumber() {
        return roomNumber;
    }
    public void setRoomNumber(int roomNumber) {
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
    public boolean isActive() {
        return actualCheckoutDate == null;
    }
    public void addServiceUsage(ServiceUsage usage) {
        serviceUsages.add(usage);
    }
    public List<ServiceUsage> getServiceUsages() {
        return Collections.unmodifiableList(serviceUsages);
    }

    public long getNights() {
        LocalDate end = (actualCheckoutDate != null) ? actualCheckoutDate : plannedCheckoutDate;
        long nights = ChronoUnit.DAYS.between(checkInDate, end);
        return Math.max(nights, 1);
    }

    @Override
    public String toString() {
        String checkoutInfo = (actualCheckoutDate != null)
                ? "выселен: " + actualCheckoutDate
                : "план. выселение: " + plannedCheckoutDate;
        return "Проживание #" + id + ": гость '" + guestName + "', номер " + roomNumber
                + ", заселён: " + checkInDate + ", " + checkoutInfo;
    }
}
