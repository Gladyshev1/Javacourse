package hotel.model.criteria;

/** Критерии сортировки списка номеров. Enum задаёт закрытый набор допустимых констант. */
public enum RoomSortCriteria {
    PRICE("По цене"),
    CAPACITY("По вместимости"),
    STARS("По количеству звёзд");

    private final String label;

    RoomSortCriteria(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
