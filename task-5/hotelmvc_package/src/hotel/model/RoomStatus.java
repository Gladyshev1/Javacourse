package hotel.model;

public enum RoomStatus {
    FREE("Свободен"),
    OCCUPIED("Занят"),
    MAINTENANCE("На ремонте/обслуживании");

    private final String description;

    RoomStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description;
    }
}
