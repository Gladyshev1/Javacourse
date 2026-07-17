package hotel.model.criteria;

public enum StaySortCriteria {
    ALPHABET("По алфавиту"),
    CHECKOUT_DATE("По дате освобождения номера");

    private final String label;

    StaySortCriteria(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
