package hotel.model;

public enum PriceCategory {
    ROOM("Номер"),
    SERVICE("Услуга");

    private final String description;

    PriceCategory(String description) {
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
