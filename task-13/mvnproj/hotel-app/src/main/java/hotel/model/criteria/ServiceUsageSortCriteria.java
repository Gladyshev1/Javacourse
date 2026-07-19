package hotel.model.criteria;

public enum ServiceUsageSortCriteria {
    PRICE("По цене"),
    DATE("По дате");

    private final String label;

    ServiceUsageSortCriteria(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
